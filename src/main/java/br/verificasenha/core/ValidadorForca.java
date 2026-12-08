package br.verificasenha.core;

import java.util.ArrayList;
import java.util.List;

/** Avalia a força de uma senha por regras básicas (tamanho, variedade de caracteres). */
public final class ValidadorForca {

    public record Resultado(int pontuacao, List<String> dicas) {
        public String classificacao() {
            return switch (pontuacao) {
                case 0, 1 -> "MUITO FRACA";
                case 2 -> "FRACA";
                case 3 -> "MÉDIA";
                case 4 -> "BOA";
                default -> "FORTE";
            };
        }
    }

    private ValidadorForca() { }

    public static Resultado avaliar(String senha) {
        List<String> dicas = new ArrayList<>();
        if (senha == null || senha.isEmpty()) {
            return new Resultado(0, List.of("Senha vazia."));
        }
        int pontos = 0;
        if (senha.length() >= 12) pontos++; else dicas.add("Use pelo menos 12 caracteres.");
        if (senha.chars().anyMatch(Character::isUpperCase)) pontos++; else dicas.add("Inclua letra maiúscula.");
        if (senha.chars().anyMatch(Character::isLowerCase)) pontos++; else dicas.add("Inclua letra minúscula.");
        if (senha.chars().anyMatch(Character::isDigit)) pontos++; else dicas.add("Inclua número.");
        if (senha.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) pontos++; else dicas.add("Inclua símbolo.");
        return new Resultado(pontos, dicas);
    }
}
