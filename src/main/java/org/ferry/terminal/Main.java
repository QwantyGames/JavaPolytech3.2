package org.ferry.terminal;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.datafaker.Faker;
import org.ferry.terminal.billing.FerryTerminal;
import org.ferry.terminal.exception.DuplicateTicketException;
import org.ferry.terminal.exception.InvalidEmailException;
import org.ferry.terminal.model.CorporateTicket;
import org.ferry.terminal.model.FerryTicket;
import org.ferry.terminal.model.Option;
import org.ferry.terminal.model.UserTicket;
import org.ferry.terminal.service.impl.EmailNotification;


public class Main {

    private static final int CLIENTS_COUNT = 50;

    private static final String[] TICKET_TYPES =
            {"Пешеход", "С мотоциклом", "С легковым авто"};

    private static final Option[] OPTION_POOL = {
            new Option("Место для автомобиля", 2000.0),
            new Option("Питание на борту", 800.0),
            new Option("Wi-Fi", 300.0),
            new Option("Каюта повышенной комфортности", 1500.0),
            new Option("Приоритетная посадка", 500.0)
    };

    public static void main(String[] args) {

        FerryTerminal terminal = new FerryTerminal(new EmailNotification());

        // === Этап 3. Генерация базы клиентов через Datafaker ===
        System.out.println("=== Генерация базы клиентов (Datafaker) ===\n");
        generateClients(terminal, CLIENTS_COUNT);
        System.out.println("В базе зарегистрировано клиентов: "
                + terminal.getDatabase().size());

        // === Демонстрация @SuperBuilder из Lombok ===
        System.out.println("\n=== Создание билета через @SuperBuilder (Lombok) ===\n");
        FerryTicket builtTicket = UserTicket.builder()
                .passengerName("Тест Билдеров")
                .basePrice(3000.0)
                .ticketType("С мотоциклом")
                .build();
        builtTicket.addOption(new Option("Wi-Fi", 300.0));
        try {
            terminal.registerTicket("builder@mail.ru", builtTicket);
            System.out.println("Билет через builder(): " + builtTicket);
        } catch (DuplicateTicketException | InvalidEmailException e) {
            System.out.println("[ОШИБКА регистрации] " + e.getMessage());
        }

        // === Этап 4. Аналитика через Stream API ===
        System.out.println("\n=== Аналитика базы (Stream API) ===\n");

        double vipThreshold = 10000.0;
        List<FerryTicket> vipClients = terminal.findVipClients(vipThreshold);
        System.out.printf("VIP-клиенты с чеком дороже %.2f руб. (%d шт.):%n",
                vipThreshold, vipClients.size());
        vipClients.stream()
                .map(t -> String.format("  - %s (%s): %.2f руб.",
                        t.getPassengerName(), t.getTicketType(), t.calculateFinalPrice()))
                .forEach(System.out::println);

        System.out.printf("%nПотенциальная выручка по всей базе: %.2f руб.%n",
                terminal.calculateTotalRevenue());

        System.out.println("\nКоличество билетов по типам:");
        for (String type : TICKET_TYPES) {
            System.out.printf("  %s: %d шт.%n", type, terminal.countByTicketType(type));
        }

        System.out.println("\nГруппировка клиентов по типам билетов:");
        Map<String, List<FerryTicket>> grouped = terminal.groupByTicketType();
        grouped.forEach((type, tickets) ->
                System.out.println("  " + type + " -> " + tickets.size() + " клиент(ов)"));

        System.out.printf("%nСредний чек по базе: %.2f руб.%n",
                terminal.calculateAverageCheck());

        System.out.println("\nПрограмма завершилась штатно.");
    }

    /**
     * Метод-генератор: наполняет базу HashMap реалистичными клиентами.
     * Имена, email и набор услуг случайны; часть клиентов — корпоративные.
     */
    private static void generateClients(FerryTerminal terminal, int count) {
        Faker faker = new Faker(Locale.ENGLISH);
        Random random = new Random();

        int created = 0;
        while (created < count) {
            FerryTicket ticket;

            // ~20% клиентов — корпоративные
            if (random.nextInt(100) < 20) {
                ticket = new CorporateTicket(
                        faker.company().name(),
                        1500.0 + random.nextInt(4000),
                        "Пешеход",
                        2 + random.nextInt(20));
            } else {
                ticket = new UserTicket(
                        faker.name().fullName(),
                        1500.0 + random.nextInt(4000),
                        TICKET_TYPES[random.nextInt(TICKET_TYPES.length)]);
            }

            // Случайный набор доп. услуг (0..3)
            int optionsCount = random.nextInt(4);
            for (int i = 0; i < optionsCount; i++) {
                ticket.addOption(OPTION_POOL[random.nextInt(OPTION_POOL.length)]);
            }

            ticket.deposit(100000.0);

            // Настоящий формат email; при дубликате ключа — повторная генерация
            String email = faker.internet().emailAddress();
            try {
                terminal.registerTicket(email, ticket);
                created++;
            } catch (DuplicateTicketException | InvalidEmailException e) {
                System.out.println("[Генератор] Пропуск записи: " + e.getMessage());
            }
        }
    }
}
