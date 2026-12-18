package org.ferry.terminal.exception;

/**
 * ПРОВЕРЯЕМОЕ исключение (Exception).
 * Выбрасывается при попытке зарегистрировать пользователя с email,
 * который уже существует в HashMap. Заставляет перед put()
 * проверять наличие ключа через containsKey().
 */
public class DuplicateTicketException extends Exception {

    public DuplicateTicketException(String message) {
        super(message);
    }
}
