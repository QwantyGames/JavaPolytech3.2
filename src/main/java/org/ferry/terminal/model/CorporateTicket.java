package org.ferry.terminal.model;

import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.ferry.terminal.exception.InvalidTicketException;

/**
 * Корпоративный билет для юридических лиц (аналог CorporateSubscription).
 * Цена = (базовая цена * коэффициент тарифа + услуги) * activeLicensesCount.
 * Промокоды корпорациям не применяются.
 */
@Getter
@ToString(callSuper = true)
@SuperBuilder
public class CorporateTicket extends FerryTicket {

    private final int activeLicensesCount; // количество мест для сотрудников

    public CorporateTicket(String companyName, double basePrice,
                           String ticketType, int activeLicensesCount) {
        super(companyName, basePrice, ticketType);

        if (activeLicensesCount < 1) {
            throw new InvalidTicketException("Количество лицензий не может быть меньше 1 ("
                    + activeLicensesCount + ")");
        }
        this.activeLicensesCount = activeLicensesCount;
    }

    @Override
    public double calculateFinalPrice() {
        double perLicense = getBasePrice() * getTariffCoefficient() + calculateOptionsTotal();
        // Промокод к корпоративным билетам не применяется — множитель скидки не используем
        return perLicense * activeLicensesCount;
    }
}
