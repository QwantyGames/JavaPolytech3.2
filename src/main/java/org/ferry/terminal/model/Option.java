package org.ferry.terminal.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * Дополнительная услуга к билету (например: «Место для автомобиля»,
 * «Питание на борту», «Wi-Fi»). Элемент коллекции List&lt;Option&gt;.
 *
 * Геттеры, конструктор и toString() сгенерированы Lombok
 * на этапе компиляции — шаблонный код из класса удален.
 */
@Getter
@AllArgsConstructor
@Builder
@ToString
public class Option {

    private final String name;
    private final double price;
}
