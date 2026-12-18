package org.ferry.terminal.exception;

/**
 * НЕПРОВЕРЯЕМОЕ исключение (RuntimeException).
 * Выбрасывается в конструкторах моделей, если базовая стоимость билета
 * меньше или равна нулю или имя владельца пустое.
 * Аналог InvalidSubscriptionException из задания.
 */
public class InvalidTicketException extends RuntimeException {

    public InvalidTicketException(String message) {
        super(message);
    }
}
