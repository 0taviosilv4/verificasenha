package br.verificasenha.core;

import br.verificasenha.modelo.ResultadoVerificacao;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Verifica se uma senha apareceu em vazamentos conhecidos, usando o modelo de
 * K-ANONIMATO da API pública e gratuita "Have I Been Pwned — Pwned Passwords"
 * (criada pelo pesquisador de segurança Troy Hunt).
 *
 * Como funciona, com foco total em privacidade:
 *   1. A senha é transformada em hash SHA-1 LOCALMENTE, nesta máquina.
 *   2. Só os 5 primeiros caracteres do hash (o "prefixo") são enviados à API.
 *   3. A API devolve todos os sufixos de hash que começam com aquele prefixo
 *      (tipicamente centenas ou milhares), cada um com a contagem de vezes
 *      que apareceu em vazamentos.
 *   4. A comparação com o sufixo completo é feita LOCALMENTE.
 *
 * Resultado: a senha real nunca é enviada pela rede, nem mesmo o hash completo.
 * É o mesmo modelo usado pelo Google Chrome e pelo 1Password para avisar sobre
 * senhas comprometidas sem comprometer a privacidade do usuário.
 */
public class VerificadorVazamento {

    private static final String URL_BASE = "https://api.pwnedpasswords.com/range/";
    private final HttpClient cliente;

    public VerificadorVazamento() {
        this.cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public ResultadoVerificacao verificar(String senha) throws IOException, InterruptedException {
        if (senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("Senha vazia.");
        }
        String hash = HashUtil.sha1Hex(senha);
        String prefixo = hash.substring(0, 5);
        String sufixoAlvo = hash.substring(5);

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + prefixo))
                .header("User-Agent", "VerificaSenha-Educativo/1.0 (uso pessoal, ver README)")
                .header("Add-Padding", "true")
                .timeout(Duration.ofSeconds(8))
                .GET()
                .build();

        HttpResponse<String> resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());
        if (resposta.statusCode() != 200) {
            throw new IOException("API retornou status HTTP " + resposta.statusCode());
        }

        for (String linha : resposta.body().split("\\r?\\n")) {
            String[] partes = linha.split(":");
            if (partes.length == 2 && partes[0].trim().equalsIgnoreCase(sufixoAlvo)) {
                long vezes = Long.parseLong(partes[1].trim());
                if (vezes > 0) {
                    return new ResultadoVerificacao(true, vezes, "API Have I Been Pwned");
                }
            }
        }
        return new ResultadoVerificacao(false, 0, "API Have I Been Pwned");
    }
}
