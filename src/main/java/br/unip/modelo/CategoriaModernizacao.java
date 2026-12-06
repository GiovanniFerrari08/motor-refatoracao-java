package br.unip.modelo;

public enum CategoriaModernizacao {
    SINTATICA("Sintática e Legibilidade"),
    ARQUITETURAL("Arquitetura e Performance");

    private final String descricao;

    CategoriaModernizacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}