package org.ferry.terminal.service;

/**
 * Архитектурный контракт сервиса уведомлений.
 */
public interface NotificationService {

    void sendNotification(String message, String recipient);
}
