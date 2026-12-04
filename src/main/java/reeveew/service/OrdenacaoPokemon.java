package reeveew.service;

public enum OrdenacaoPokemon {
    NUMERO_CRESCENTE("Nº da Pokédex (crescente)"),
    NUMERO_DECRESCENTE("Nº da Pokédex (decrescente)"),
    NOME_CRESCENTE("Nome (A–Z)"),
    NOME_DECRESCENTE("Nome (Z–A)");

    private final String descricao;

    OrdenacaoPokemon(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
