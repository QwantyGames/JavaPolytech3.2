package org.ferry.terminal.exception;

/**
 * НЕПРОВЕРЯЕМОЕ исключение (RuntimeException).
 * Выбрасывается на этапе регистрации, если email не проходит
 * базовую валидацию (символ '@', доменная зона и т.д.).
 */
public class InvalidEmailException extends RuntimeException {

    public InvalidEmailException(String message) {
        super(message);
    }
}
