package br.verificasenha.core;

import br.verificasenha.modelo.ResultadoVerificacao;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Base de DEMONSTRAÇÃO totalmente offline, para quem está sem internet ou quer
 * testar o programa sem depender da API externa.
 *
 * Contém hashes de senhas extremamente comuns (as mais usadas do mundo, segundo
 * rankings públicos de senhas vazadas). Isto NÃO é uma cópia de nenhuma base de
 * vazamentos real — é apenas uma lista ilustrativa de ~20 senhas notoriamente
 * fracas, usada só para ensinar o conceito sem precisar de rede.
 */
public final class BaseOfflineDemo {

    private static final List<String> SENHAS_NOTORIAMENTE_FRACAS = List.of(
            "123456", "password", "123456789", "qwerty", "12345678", "111111",
            "123123", "abc123", "admin", "letmein", "welcome", "monkey",
            "dragon", "iloveyou", "senha", "brasil", "12345", "1234567",
            "football", "sunshine", "senha123", "vitoria", "flamengo"
    );

    private static final Set<String> HASHES = new HashSet<>();
    static {
        for (String s : SENHAS_NOTORIAMENTE_FRACAS) {
            HASHES.add(HashUtil.sha1Hex(s));
        }
    }

    private BaseOfflineDemo() { }

    public static ResultadoVerificacao verificar(String senha) {
        boolean encontrada = HASHES.contains(HashUtil.sha1Hex(senha));
        String origem = "Base de demonstração offline (ilustrativa, não é a base real de vazamentos)";
        return new ResultadoVerificacao(encontrada, encontrada ? -1 : 0, origem);
    }
}
