package br.verificasenha.modelo;

/** Resultado da checagem de uma senha contra uma base de vazamentos. */
public record ResultadoVerificacao(boolean vazada, long vezesEncontrada, String origem) { }
