package reeveew.exception;

public class PokemonInvalido extends RuntimeException {
    public PokemonInvalido(String message) {
        super(message);
    }
    
    public PokemonInvalido(String message, Throwable cause) {
        super(message, cause);
    }
}