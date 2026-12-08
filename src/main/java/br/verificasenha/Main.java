package br.verificasenha;

import br.verificasenha.core.BaseOfflineDemo;
import br.verificasenha.core.ValidadorForca;
import br.verificasenha.core.VerificadorVazamento;
import br.verificasenha.modelo.ResultadoVerificacao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Interface de console do VerificaSenha.
 *
 * Objetivo: ajudar qualquer pessoa (não só programadores) a descobrir se uma
 * senha que ela usa já apareceu em vazamentos públicos conhecidos — sem nunca
 * enviar a senha real pela rede. Veja o README para entender o funcionamento.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        Scanner in = new Scanner(System.in);

        System.out.println("""
                ===== VERIFICASENHA — verificador de vazamento de senhas =====
                Este programa checa, de forma PRIVADA, se uma senha já apareceu
                em vazamentos públicos conhecidos (técnica de k-anonimato).
                """);
        System.out.println("1) Verificar uma senha (online, via API Have I Been Pwned)");
        System.out.println("2) Verificar uma senha (offline, base de demonstração)");
        System.out.println("3) Verificar uma lista de senhas de um arquivo (uma por linha)");
        System.out.print("Escolha [1]: ");
        String opcao = in.hasNextLine() ? in.nextLine().trim() : "1";

        switch (opcao) {
            case "3" -> verificarArquivo(in);
            case "2" -> verificarUnica(in, false);
            default -> verificarUnica(in, true);
        }
    }

    private static void verificarUnica(Scanner in, boolean online) throws Exception {
        System.out.print("Digite a senha a verificar: ");
        String senha = in.hasNextLine() ? in.nextLine() : "";
        if (senha.isEmpty()) {
            System.out.println("Nenhuma senha informada.");
            return;
        }
        imprimirResultado(senha, checar(senha, online));
    }

    private static void verificarArquivo(Scanner in) throws Exception {
        System.out.println("""

                ATENÇÃO: o arquivo deve ter UMA senha por linha, em texto puro.
                Depois de usar, apague o arquivo — não deixe senhas em texto puro
                salvas no disco.""");
        System.out.print("Caminho do arquivo: ");
        String caminho = in.hasNextLine() ? in.nextLine().trim() : "";
        Path p = Path.of(caminho);
        if (!Files.exists(p)) {
            System.out.println("Arquivo não encontrado: " + caminho);
            return;
        }
        System.out.print("Usar verificação online? (S/n): ");
        boolean online = !("n".equalsIgnoreCase(in.hasNextLine() ? in.nextLine().trim() : "s"));

        List<String> senhas = Files.readAllLines(p).stream().filter(l -> !l.isBlank()).toList();
        System.out.println("\nVerificando " + senhas.size() + " senha(s)...\n");

        int vazadas = 0;
        for (int i = 0; i < senhas.size(); i++) {
            ResultadoVerificacao r = checar(senhas.get(i), online);
            String status = r.vazada() ? "VAZADA" : "ok";
            System.out.printf("[%d/%d] %-8s%n", i + 1, senhas.size(), status);
            if (r.vazada()) vazadas++;
        }
        System.out.println("\nResumo: " + vazadas + " de " + senhas.size() + " senha(s) já apareceram em vazamentos.");
        System.out.println("Recomendação: troque imediatamente qualquer senha marcada como VAZADA,");
        System.out.println("e use uma senha única e forte para cada conta (considere um gerenciador de senhas).");
    }

    private static ResultadoVerificacao checar(String senha, boolean online) throws Exception {
        if (!online) return BaseOfflineDemo.verificar(senha);
        try {
            return new VerificadorVazamento().verificar(senha);
        } catch (IOException | InterruptedException e) {
            System.out.println("(Sem conexão com a API — usando base offline. Detalhe: " + e.getMessage() + ")");
            return BaseOfflineDemo.verificar(senha);
        }
    }

    private static void imprimirResultado(String senha, ResultadoVerificacao resultado) {
        var forca = ValidadorForca.avaliar(senha);
        System.out.println("\nForça da senha: " + forca.classificacao() + " (" + forca.pontuacao() + "/5)");
        forca.dicas().forEach(d -> System.out.println(" - " + d));

        System.out.println();
        if (resultado.vazada()) {
            System.out.println("ALERTA: esta senha JÁ APARECEU em vazamentos conhecidos!");
            if (resultado.vezesEncontrada() > 0) {
                System.out.println("  Encontrada " + resultado.vezesEncontrada() + " vez(es). Fonte: " + resultado.origem());
            } else {
                System.out.println("  Fonte: " + resultado.origem());
            }
            System.out.println("  Recomendação: troque esta senha imediatamente, em todos os lugares onde ela é usada.");
        } else {
            System.out.println("OK: esta senha não foi encontrada na base consultada (" + resultado.origem() + ").");
            System.out.println("  Isso não garante 100% de segurança, mas é um bom sinal.");
        }
    }
}
