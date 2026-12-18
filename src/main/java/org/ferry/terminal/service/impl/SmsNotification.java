package org.ferry.terminal.service.impl;

import org.ferry.terminal.service.NotificationService;

/**
 * Отправка уведомлений по SMS.
 */
public class SmsNotification implements NotificationService {

    /** Номер: +7XXXXXXXXXX или 8XXXXXXXXXX. */
    private static final String PHONE_PATTERN = "^(\\+7|8)\\d{10}$";

    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient == null || !recipient.matches(PHONE_PATTERN)) {
            throw new IllegalArgumentException("Некорректный номер '" + recipient
                    + "': ожидается формат +7XXXXXXXXXX или 8XXXXXXXXXX. SMS не отправлено.");
        }
        System.out.println("[SMS] На номер " + recipient
                + " отправлено сообщение: " + message);
    }
}
