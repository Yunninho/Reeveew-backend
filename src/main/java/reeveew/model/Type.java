package reeveew.model;

import java.util.Optional;

public enum Type {
    NORMAL(1), PLANTA(2), AGUA(3), FOGO(4), TERRESTRE(5), LUTADOR(6),
    VOADOR(7), ELETRICO(8), PSIQUICO(9), SOMBRIO(10), GELO(11), FANTASMA(12),
    PEDRA(13), INSETO(14), VENENO(15), METAL(16), DRAGAO(17), FADA(18);

    private final int valor;

    Type(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }

    public int getPokeApiId() {
        return switch (this) {
            case NORMAL -> 1;
            case LUTADOR -> 2;
            case VOADOR -> 3;
            case VENENO -> 4;
            case TERRESTRE -> 5;
            case PEDRA -> 6;
            case INSETO -> 7;
            case FANTASMA -> 8;
            case METAL -> 9;
            case FOGO -> 10;
            case AGUA -> 11;
            case PLANTA -> 12;
            case ELETRICO -> 13;
            case PSIQUICO -> 14;
            case GELO -> 15;
            case DRAGAO -> 16;
            case SOMBRIO -> 17;
            case FADA -> 18;
        };
    }

    public static Optional<Type> fromPokeApiName(String nome) {
        if (nome == null) {
            return Optional.empty();
        }
        return switch (nome.toLowerCase(java.util.Locale.ROOT)) {
            case "normal" -> Optional.of(NORMAL);
            case "fighting" -> Optional.of(LUTADOR);
            case "flying" -> Optional.of(VOADOR);
            case "poison" -> Optional.of(VENENO);
            case "ground" -> Optional.of(TERRESTRE);
            case "rock" -> Optional.of(PEDRA);
            case "bug" -> Optional.of(INSETO);
            case "ghost" -> Optional.of(FANTASMA);
            case "steel" -> Optional.of(METAL);
            case "fire" -> Optional.of(FOGO);
            case "water" -> Optional.of(AGUA);
            case "grass" -> Optional.of(PLANTA);
            case "electric" -> Optional.of(ELETRICO);
            case "psychic" -> Optional.of(PSIQUICO);
            case "ice" -> Optional.of(GELO);
            case "dragon" -> Optional.of(DRAGAO);
            case "dark" -> Optional.of(SOMBRIO);
            case "fairy" -> Optional.of(FADA);
            default -> Optional.empty();
        };
    }
}
