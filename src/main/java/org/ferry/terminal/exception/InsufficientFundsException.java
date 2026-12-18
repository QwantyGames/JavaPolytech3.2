package org.ferry.terminal.exception;

/**
 * ПРОВЕРЯЕМОЕ исключение (Exception).
 * Выбрасывается сервисом оплаты, если у пассажира
 * (или корпоративного клиента) не хватает баланса для списания.
 */
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
