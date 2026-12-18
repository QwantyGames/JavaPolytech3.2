package org.ferry.terminal.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.ToString;
import org.ferry.terminal.exception.InvalidPromoCodeException;
import org.ferry.terminal.exception.PromoCodeExpiredException;

/**
 * Промокод на скидку со сроком действия.
 * Конструктор оставлен ручным — он содержит валидацию
 * (Lombok не заменяет бизнес-проверки), геттеры генерирует Lombok.
 */
@Getter
@ToString
public class PromoCode {

    /** Допустимые символы кода: латиница, цифры, дефис и подчеркивание. */
    private static final String CODE_PATTERN = "[A-Za-z0-9_-]+";

    private final String code;
    private final double discountPercent;
    private final LocalDate expirationDate;

    public PromoCode(String code, double discountPercent, LocalDate expirationDate) {
        if (code == null || code.isBlank()) {
            throw new InvalidPromoCodeException("Код промокода не может быть пустым");
        }
        if (!code.matches(CODE_PATTERN)) {
            throw new InvalidPromoCodeException("Код промокода '" + code
                    + "' содержит недопустимые символы (разрешены: буквы, цифры, '-', '_')");
        }
        if (discountPercent < 0 || discountPercent > 100) {
            throw new InvalidPromoCodeException("Некорректная скидка " + discountPercent
                    + "%: допустимо от 0 до 100%");
        }
        if (expirationDate == null) {
            throw new InvalidPromoCodeException("Не задан срок действия промокода");
        }

        this.code = code.toUpperCase();
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }

    /** Просрочен ли промокод на текущую дату. */
    public boolean isExpired() {
        return LocalDate.now().isAfter(expirationDate);
    }

    /**
     * Проверка срока действия: если промокод просрочен — проверяемое исключение.
     */
    public void ensureNotExpired() throws PromoCodeExpiredException {
        if (isExpired()) {
            throw new PromoCodeExpiredException("Срок действия промокода '" + code
                    + "' истек " + expirationDate);
        }
    }
}
