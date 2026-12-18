package org.ferry.terminal.billing;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.ferry.terminal.exception.DuplicateTicketException;
import org.ferry.terminal.exception.InsufficientFundsException;
import org.ferry.terminal.exception.InvalidEmailException;
import org.ferry.terminal.exception.TicketNotFoundException;
import org.ferry.terminal.model.FerryTicket;
import org.ferry.terminal.service.NotificationService;

/**
 * Сервисный слой (аналог Billing) с базой данных на HashMap.
 *
 * Рефакторинг ЛР №3 ч.2:
 * — конструктор генерирует Lombok (@RequiredArgsConstructor), DI сохранен;
 * — вся аналитика переписана на Stream API: циклы for/while
 *   в методах аналитики больше не используются.
 */
@RequiredArgsConstructor
public class FerryTerminal {

    // Глобальная статистика проведенных платежей (статика сохраняется)
    private static int totalOrdersCount = 0;
    private static double totalRevenue = 0.0;

    private final NotificationService notificationService;

    /** База данных клиентов: интерфейс Map, реализация HashMap. */
    @Getter
    private final Map<String, FerryTicket> database = new HashMap<>();

    /**
     * Регистрация клиента: перед put() проверяем ключ через containsKey().
     */
    public void registerTicket(String email, FerryTicket ticket)
            throws DuplicateTicketException {

        if (email == null || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidEmailException("Некорректный email регистрации: '" + email + "'");
        }
        if (ticket == null) {
            throw new IllegalArgumentException("Билет не может быть null");
        }
        if (database.containsKey(email)) {
            throw new DuplicateTicketException("Пользователь с email " + email
                    + " уже зарегистрирован в FerryService!");
        }
        database.put(email, ticket);
    }

    /**
     * Проведение оплаты по email с проверкой баланса.
     */
    public void processPaymentByEmail(String email)
            throws TicketNotFoundException, InsufficientFundsException {

        FerryTicket ticket = database.get(email);
        if (ticket == null) {
            throw new TicketNotFoundException("Пользователь с email " + email
                    + " не зарегистрирован в FerryService!");
        }

        double finalPrice = ticket.calculateFinalPrice();

        if (ticket.getBalance() < finalPrice) {
            throw new InsufficientFundsException(String.format(
                    "Недостаточно средств у '%s': цена %.2f руб., баланс %.2f руб.",
                    ticket.getPassengerName(), finalPrice, ticket.getBalance()));
        }

        ticket.withdraw(finalPrice);
        totalOrdersCount++;
        totalRevenue += finalPrice;

        String message = String.format(
                "Оплачен билет '%s'. Списано: %.2f руб. Услуг подключено: %d.",
                ticket.getTicketType(), finalPrice, ticket.getAppliedOptions().size());

        notificationService.sendNotification(message, email);
    }

    // ============ Аналитика на Stream API (без циклов for/while) ============

    /** 1. Фильтрация: VIP-клиенты, чей итоговый чек дороже заданной суммы. */
    public List<FerryTicket> findVipClients(double minAmount) {
        return database.values().stream()
                .filter(ticket -> ticket.calculateFinalPrice() > minAmount)
                .toList();
    }

    /** 2. Агрегация: общая выручка по всей базе (ссылка на метод). */
    public double calculateTotalRevenue() {
        return database.values().stream()
                .mapToDouble(FerryTicket::calculateFinalPrice)
                .sum();
    }

    /** 3. Статистика: количество билетов заданного типа. */
    public long countByTicketType(String ticketType) {
        return database.values().stream()
                .filter(ticket -> ticket.getTicketType().equalsIgnoreCase(ticketType))
                .count();
    }

    /** 4. Группировка клиентов по типу билета. */
    public Map<String, List<FerryTicket>> groupByTicketType() {
        return database.values().stream()
                .collect(Collectors.groupingBy(FerryTicket::getTicketType));
    }

    /** 5. Средний чек по базе (дополнительная аналитика). */
    public double calculateAverageCheck() {
        return database.values().stream()
                .mapToDouble(FerryTicket::calculateFinalPrice)
                .average()
                .orElse(0.0);
    }

    // Геттеры статистики платежей
    public static int getTotalOrdersCount() {
        return totalOrdersCount;
    }

    public static double getTotalRevenue() {
        return totalRevenue;
    }

    public static void printGlobalStats() {
        System.out.println("\n========== СТАТИСТИКА ПАРОМНОГО ТЕРМИНАЛА ==========");
        System.out.println("Количество оплаченных билетов: " + getTotalOrdersCount());
        System.out.printf("Фактически собрано: %.2f руб.%n", getTotalRevenue());
        System.out.println("====================================================");
    }
}
