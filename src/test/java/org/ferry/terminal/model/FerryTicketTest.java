package org.ferry.terminal.model;

import java.time.LocalDate;
import org.ferry.terminal.exception.InvalidPromoCodeException;
import org.ferry.terminal.exception.InvalidTicketException;
import org.ferry.terminal.exception.PromoCodeExpiredException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Модульные тесты расчета стоимости и валидации моделей (паттерн AAA).
 */
class FerryTicketTest {

    @Test
    void calculateFinalPriceAppliesTariffOptionsAndPromo() {
        // Arrange — база 3000, тариф «С легковым авто» (x3.5), две услуги, промокод 10%
        FerryTicket ticket = new UserTicket("Александр", 3000.0, "С легковым авто");
        ticket.addOption(new Option("Место для автомобиля", 2000.0));
        ticket.addOption(new Option("Питание на борту", 800.0));
        ticket.setAppliedPromo(new PromoCode("SALE10", 10.0, LocalDate.now().plusDays(5)));

        // Act
        double price = ticket.calculateFinalPrice();

        // Assert — (3000 * 3.5 + 2000 + 800) * 0.9 = 11970
        assertEquals(11970.0, price, 0.01);
    }

    @Test
    void corporateTicketMultipliesByLicensesAndIgnoresPromo() {
        // Arrange — (3000 * 1.0 + 500) * 5 лицензий, промокод не должен сработать
        CorporateTicket ticket =
                new CorporateTicket("ООО «Волга-Тур»", 3000.0, "Пешеход", 5);
        ticket.addOption(new Option("Wi-Fi", 500.0));
        ticket.setAppliedPromo(new PromoCode("SALE50", 50.0, LocalDate.now().plusDays(5)));

        // Act
        double price = ticket.calculateFinalPrice();

        // Assert
        assertEquals(17500.0, price, 0.01);
    }

    @Test
    void constructorThrowsOnNegativeBasePrice() {
        // Arrange — некорректная цена

        // Act + Assert — непроверяемое исключение при создании
        assertThrows(InvalidTicketException.class,
                () -> new UserTicket("Мария", -500.0));
    }

    @Test
    void constructorThrowsOnBlankOwnerName() {
        // Act + Assert
        assertThrows(InvalidTicketException.class,
                () -> new UserTicket("   ", 1000.0));
    }

    @Test
    void expiredPromoIsDetected() {
        // Arrange — срок действия истек вчера
        PromoCode expired = new PromoCode("FERRY10", 10.0, LocalDate.now().minusDays(1));

        // Act + Assert — проверяемое исключение при явной проверке срока
        assertThrows(PromoCodeExpiredException.class, expired::ensureNotExpired);
    }

    @Test
    void invalidPromoCodeIsRejected() {
        // Act + Assert — пробелы в коде и скидка > 100% запрещены
        assertThrows(InvalidPromoCodeException.class,
                () -> new PromoCode("ПРОМО С ПРОБЕЛАМИ", 10.0, LocalDate.now().plusDays(1)));
        assertThrows(InvalidPromoCodeException.class,
                () -> new PromoCode("SALE", 150.0, LocalDate.now().plusDays(1)));
    }

    @Test
    void addOptionRejectsNull() {
        // Arrange
        FerryTicket ticket = new UserTicket("Иван", 2000.0);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> ticket.addOption(null));
    }

    @Test
    void lombokBuilderCreatesValidTicket() {
        // Arrange + Act — билет собирается через @SuperBuilder
        FerryTicket ticket = UserTicket.builder()
                .passengerName("Строитель")
                .basePrice(3000.0)
                .ticketType("С мотоциклом")
                .build();

        // Assert — 3000 * 2.0
        assertEquals("Строитель", ticket.getPassengerName());
        assertEquals(6000.0, ticket.calculateFinalPrice(), 0.01);
    }
}
