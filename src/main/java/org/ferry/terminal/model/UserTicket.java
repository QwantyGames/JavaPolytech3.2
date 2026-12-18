package org.ferry.terminal.model;

import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Билет физического лица (аналог UserSubscription).
 * Цена = (базовая цена * коэффициент тарифа + услуги) * скидка промокода.
 */
@ToString(callSuper = true)
@SuperBuilder
public class UserTicket extends FerryTicket {

    public UserTicket(String passengerName, double basePrice, String ticketType) {
        super(passengerName, basePrice, ticketType);
    }

    public UserTicket(String passengerName, double basePrice) {
        super(passengerName, basePrice, "Пешеход");
    }

    @Override
    public double calculateFinalPrice() {
        double total = getBasePrice() * getTariffCoefficient() + calculateOptionsTotal();
        return total * calculatePromoMultiplier();
    }
}
