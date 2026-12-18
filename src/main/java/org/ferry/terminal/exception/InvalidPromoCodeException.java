package org.ferry.terminal.exception;

/**
 * НЕПРОВЕРЯЕМОЕ исключение (RuntimeException).
 * Выбрасывается при создании промокода, если строка кода пустая,
 * содержит некорректные символы (например, пробелы) или скидка
 * выходит за разумные пределы (больше 100% или отрицательная).
 */
public class InvalidPromoCodeException extends RuntimeException {

    public InvalidPromoCodeException(String message) {
        super(message);
    }
}
