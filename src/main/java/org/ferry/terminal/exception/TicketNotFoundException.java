package org.ferry.terminal.exception;

/**
 * ПРОВЕРЯЕМОЕ исключение (Exception).
 * Выбрасывается сервисным слоем при попытке найти или оплатить
 * билет по email, которого нет в базе данных (HashMap).
 * Аналог SubscriptionNotFoundException из задания.
 */
public class TicketNotFoundException extends Exception {

    public TicketNotFoundException(String message) {
        super(message);
    }
}
