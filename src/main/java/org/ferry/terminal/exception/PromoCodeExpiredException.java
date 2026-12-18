package org.ferry.terminal.exception;

/**
 * ПРОВЕРЯЕМОЕ исключение (Exception).
 * Выбрасывается, если у промокода истек срок действия
 * (поле expirationDate типа LocalDate в прошлом).
 */
public class PromoCodeExpiredException extends Exception {

    public PromoCodeExpiredException(String message) {
        super(message);
    }
}
