package reeveew.exception;

public class FalhaLoad extends RuntimeException{
    public FalhaLoad(String message, Throwable cause) {
        super(message, cause);
    }
    public FalhaLoad(String message) {
        super(message);
    }
}
