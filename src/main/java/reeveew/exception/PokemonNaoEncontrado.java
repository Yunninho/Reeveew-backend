package reeveew.exception;

public class PokemonNaoEncontrado extends RuntimeException {
    public PokemonNaoEncontrado(String message) {
        super(message);
    }
    
    public PokemonNaoEncontrado(String message, Throwable cause) {
        super(message, cause);
    }
}