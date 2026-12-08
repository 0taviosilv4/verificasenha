package br.verificasenha;

import br.verificasenha.core.BaseOfflineDemo;
import br.verificasenha.core.HashUtil;
import br.verificasenha.core.ValidadorForca;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NucleoTest {

    @Test
    void hashShaConhecido() {
        // Vetor de teste padrão: SHA-1("") = DA39A3EE5E6B4B0D3255BFEF95601890AFD80709
        assertEquals("DA39A3EE5E6B4B0D3255BFEF95601890AFD80709", HashUtil.sha1Hex(""));
    }

    @Test
    void hashShaDeAbc() {
        // Vetor de teste padrão: SHA-1("abc") = A9993E364706816ABA3E25717850C26C9CD0D89
        assertEquals("A9993E364706816ABA3E25717850C26C9CD0D89", HashUtil.sha1Hex("abc"));
    }

    @Test
    void baseOfflineDetectaSenhaComum() {
        assertTrue(BaseOfflineDemo.verificar("123456").vazada());
        assertTrue(BaseOfflineDemo.verificar("password").vazada());
    }

    @Test
    void baseOfflineNaoMarcaSenhaForteComoVazada() {
        assertFalse(BaseOfflineDemo.verificar("X9$mK2!pQr7@vLzT-unica").vazada());
    }

    @Test
    void validadorForcaClassificaSenhaFraca() {
        assertEquals("MUITO FRACA", ValidadorForca.avaliar("123456").classificacao());
    }

    @Test
    void validadorForcaClassificaSenhaForte() {
        var r = ValidadorForca.avaliar("X9$mK2!pQr7@vLzT");
        assertTrue(r.pontuacao() >= 4);
    }

    @Test
    void validadorForcaRejeitaSenhaVazia() {
        assertEquals("MUITO FRACA", ValidadorForca.avaliar("").classificacao());
    }
}
