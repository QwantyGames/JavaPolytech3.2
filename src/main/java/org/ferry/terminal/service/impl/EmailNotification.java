package org.ferry.terminal.service.impl;

import org.ferry.terminal.exception.InvalidEmailException;
import org.ferry.terminal.service.NotificationService;

/**
 * Отправка уведомлений по электронной почте.
 */
public class EmailNotification implements NotificationService {

    /** Базовая валидация: локальная часть, '@', домен с доменной зоной. */
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient == null || !recipient.matches(EMAIL_PATTERN)) {
            throw new InvalidEmailException("Некорректный email '" + recipient
                    + "': письмо не отправлено");
        }
        System.out.println("[EMAIL] На адрес " + recipient
                + " отправлено письмо: " + message);
    }
}
