package org.ferry.terminal.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.ferry.terminal.exception.InvalidTicketException;

/**
 * Абстрактный базовый класс билета на паром (аналог Subscription).
 *
 * Рефакторинг ЛР №3 ч.2:
 * — геттеры и toString() генерирует Lombok (@Getter, @ToString);
 * — @SuperBuilder связывает билдеры родителя и наследников в одну цепочку
 *   (обычный @Builder не умеет работать с наследованием);
 * — сумма услуг считается через Stream API, а не циклом.
 */
@Getter
@ToString
@SuperBuilder
public abstract class FerryTicket {

    private final String passengerName;
    private final double basePrice;
    private final String ticketType;

    /** Промокод (только для физ. лиц). */
    @Setter
    private PromoCode appliedPromo;

    /** Баланс счета владельца для списаний. */
    @Builder.Default
    private double balance = 0.0;

    /** Динамический список дополнительных услуг (List — интерфейс, ArrayList — реализация). */
    @Builder.Default
    private final List<Option> appliedOptions = new ArrayList<>();

    /** Ручной конструктор с валидацией — используется при создании через new. */
    protected FerryTicket(String passengerName, double basePrice, String ticketType) {
        if (passengerName == null || passengerName.isBlank()) {
            throw new InvalidTicketException("Имя владельца билета не может быть пустым");
        }
        if (basePrice <= 0) {
            throw new InvalidTicketException("Базовая цена билета не может быть "
                    + "меньше или равна нулю (" + basePrice + ")");
        }
        this.passengerName = passengerName;
        this.basePrice = basePrice;
        this.ticketType = ticketType;
        this.appliedOptions = new ArrayList<>();
    }

    /**
     * Абстрактный метод расчета стоимости: каждый наследник
     * формирует итоговую цену по-своему.
     */
    public abstract double calculateFinalPrice();

    /** Добавление дополнительной услуги в коллекцию билета. */
    public void addOption(Option option) {
        if (option == null) {
            throw new IllegalArgumentException("Услуга не может быть null");
        }
        appliedOptions.add(option);
    }

    /** Суммарная стоимость всех услуг — Stream API и ссылка на метод (::). */
    protected double calculateOptionsTotal() {
        return appliedOptions.stream()
                .mapToDouble(Option::getPrice)
                .sum();
    }

    /** Скидка по промокоду (0, если промокода нет или он просрочен). */
    protected double calculatePromoMultiplier() {
        if (appliedPromo == null) {
            return 1.0;
        }
        if (appliedPromo.isExpired()) {
            System.out.println("[ADMIN LOG] Промокод '" + appliedPromo.getCode()
                    + "' просрочен (" + appliedPromo.getExpirationDate()
                    + "). Скидка не применена.");
            return 1.0;
        }
        return 1.0 - appliedPromo.getDiscountPercent() / 100.0;
    }

    /** Тарифный коэффициент типа билета. */
    protected double getTariffCoefficient() {
        return switch (ticketType) {
            case "Пешеход" -> 1.0;
            case "С мотоциклом" -> 2.0;
            case "С легковым авто" -> 3.5;
            default -> {
                System.out.println("[ADMIN LOG] Неизвестный тип билета '" + ticketType
                        + "'. Применен базовый коэффициент 1.0. Проверьте данные в системе.");
                yield 1.0;
            }
        };
    }

    // Управление балансом
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной");
        }
        this.balance += amount;
    }

    public void withdraw(double amount) {
        this.balance -= amount;
    }
}
