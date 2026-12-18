package org.ferry.terminal.billing;

import java.util.List;
import org.ferry.terminal.exception.DuplicateTicketException;
import org.ferry.terminal.exception.InsufficientFundsException;
import org.ferry.terminal.exception.TicketNotFoundException;
import org.ferry.terminal.model.FerryTicket;
import org.ferry.terminal.model.Option;
import org.ferry.terminal.model.UserTicket;
import org.ferry.terminal.service.impl.EmailNotification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Модульные тесты сервисного слоя. Каждый тест следует паттерну
 * AAA: Arrange (подготовка) — Act (действие) — Assert (проверка).
 */
class FerryTerminalTest {

    private FerryTerminal terminal;

    @BeforeEach
    void setUp() {
        terminal = new FerryTerminal(new EmailNotification());
    }

    @Test
    void processPaymentByEmailThrowsWhenEmailNotRegistered() {
        // Arrange — база пуста

        // Act + Assert — оплата несуществующего email: проверяемое исключение
        assertThrows(TicketNotFoundException.class,
                () -> terminal.processPaymentByEmail("ghost@mail.ru"));
    }

    @Test
    void registerTicketThrowsOnDuplicateEmail() throws DuplicateTicketException {
        // Arrange
        terminal.registerTicket("alex@mail.ru",
                new UserTicket("Александр", 3000.0, "Пешеход"));

        // Act + Assert — повторная регистрация того же email запрещена
        assertThrows(DuplicateTicketException.class,
                () -> terminal.registerTicket("alex@mail.ru",
                        new UserTicket("Клон", 1000.0)));
    }

    @Test
    void processPaymentThrowsWhenFundsInsufficient() throws DuplicateTicketException {
        // Arrange — баланс меньше цены билета
        FerryTicket poor = new UserTicket("Дмитрий", 2500.0, "Пешеход");
        poor.deposit(100.0);
        terminal.registerTicket("dmitry@mail.ru", poor);

        // Act + Assert
        assertThrows(InsufficientFundsException.class,
                () -> terminal.processPaymentByEmail("dmitry@mail.ru"));
    }

    @Test
    void findVipClientsReturnsOnlyAboveThreshold() throws DuplicateTicketException {
        // Arrange
        FerryTicket cheap = new UserTicket("Пеший", 1000.0, "Пешеход");           // 1000
        FerryTicket vip = new UserTicket("Богатый", 5000.0, "С легковым авто");   // 17500
        vip.addOption(new Option("Wi-Fi", 300.0));                                // 17800
        terminal.registerTicket("cheap@mail.ru", cheap);
        terminal.registerTicket("vip@mail.ru", vip);

        // Act
        List<FerryTicket> result = terminal.findVipClients(10000.0);

        // Assert — в списке только билет дороже порога
        assertEquals(1, result.size());
        assertEquals("Богатый", result.get(0).getPassengerName());
        assertTrue(result.stream()
                .allMatch(t -> t.calculateFinalPrice() > 10000.0));
    }

    @Test
    void calculateTotalRevenueSumsAllTickets() throws DuplicateTicketException {
        // Arrange — известный набор: 3000 (пешеход) и 7000 (мотоцикл 3500*2)
        terminal.registerTicket("a@mail.ru",
                new UserTicket("Первый", 3000.0, "Пешеход"));
        terminal.registerTicket("b@mail.ru",
                new UserTicket("Второй", 3500.0, "С мотоциклом"));

        // Act
        double total = terminal.calculateTotalRevenue();

        // Assert
        assertEquals(10000.0, total, 0.01);
    }

    @Test
    void countByTicketTypeCountsOnlyMatchingType() throws DuplicateTicketException {
        // Arrange
        terminal.registerTicket("a@mail.ru", new UserTicket("A", 1000.0, "Пешеход"));
        terminal.registerTicket("b@mail.ru", new UserTicket("B", 1000.0, "Пешеход"));
        terminal.registerTicket("c@mail.ru", new UserTicket("C", 1000.0, "С мотоциклом"));

        // Act
        long pedestrians = terminal.countByTicketType("Пешеход");
        long moto = terminal.countByTicketType("С мотоциклом");

        // Assert
        assertEquals(2, pedestrians);
        assertEquals(1, moto);
    }
}
