package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.stream.Collectors;

public class SimShopModel {
    private static final LocalDate REF_DATE = LocalDate.of(2026, 12, 3);
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Map<String, Integer> PRICES = Map.of(
            "Старт", 300,
            "Оптимум", 500,
            "Безлим", 900,
            "Премиум", 1500
    );

    private final List<SimSale> sales = new ArrayList<>();

    public SimShopModel() {
        loadInitialData();
    }

    private void loadInitialData() {
        String[] rows = {
                "03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Безлим",
                "03.12.2026; Иван Петров; 4512; 234567; 450-002; +79121234568; Старт",
                "03.12.2026; Ольга Иванова; 4513; 345678; 450-003; +79031112233; Оптимум",
                "01.12.2026; Пётр Соколов; 4513; 456789; 450-004; +79031112234; Премиум",
                "28.11.2026; Мария Лебедева; 4514; 567890; 450-005; +79129998877; Безлим",
                "27.11.2026; Дмитрий Ким; 4514; 678901; 450-006; +79035556677; Старт",
                "20.11.2026; Сергей Волков; 4515; 789012; 450-007; +79261112233; Оптимум",
                "15.10.2026; Елена Морозова; 4515; 890123; 450-008; +79261112234; Безлим",
                "05.03.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234569; Премиум",
                "12.12.2025; Иван Петров; 4512; 234567; 450-002; +79121234570; Старт",
                "02.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112233; Оптимум",
                "03.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112234; Безлим"
        };

        for (String row : rows) {
            String[] p = row.split(";\\s*");
            String tariff = p[6];
            sales.add(new SimSale(
                    LocalDate.parse(p[0], DATE_FMT),
                    p[1], p[2], p[3], p[4], p[5], tariff, PRICES.get(tariff)
            ));
        }
    }

    public List<SimSale> filtered(String tariff, String nameQuery) {
        String q = (nameQuery == null) ? "" : nameQuery.trim().toLowerCase();
        boolean allTariffs = (tariff == null || tariff.isEmpty() || "Все".equals(tariff));

        return sales.stream()
                .filter(s -> allTariffs || s.tariff().equals(tariff))
                .filter(s -> q.isEmpty() || s.fullName().toLowerCase().contains(q))
                .toList();
    }

    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        if (fullName == null || !fullName.trim().matches("[А-Яа-яЁёA-Za-z-]+(\\s+[А-Яа-яЁёA-Za-z-]+)+")) {
            return "Поле «ФИО»: укажите минимум два слова (только буквы и дефис)";
        }
        if (series == null || !series.trim().matches("\\d{4}")) {
            return "Поле «Серия паспорта»: требуется ровно 4 цифры";
        }
        if (number == null || !number.trim().matches("\\d{6}")) {
            return "Поле «Номер паспорта»: требуется ровно 6 цифр";
        }
        if (code == null || !code.trim().matches("\\d{3}-\\d{3}")) {
            return "Поле «Код подразделения»: формат XXX-XXX";
        }
        String cleanPhone = (phone == null) ? "" : phone.trim();
        if (!cleanPhone.matches("\\+7\\d{10}")) {
            return "Поле «Телефон»: формат +7XXXXXXXXXX (10 цифр без пробелов)";
        }
        boolean duplicatePhone = sales.stream().anyMatch(s -> s.phone().equals(cleanPhone));
        if (duplicatePhone) {
            return "Поле «Телефон»: такой номер уже есть в журнале";
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText == null ? "" : dateText.trim(), DATE_FMT);
        } catch (DateTimeParseException e) {
            return "Поле «Дата оформления»: некорректная дата (формат ДД.ММ.ГГГГ)";
        }

        if (tariff == null || !PRICES.containsKey(tariff)) {
            return "Поле «Тариф»: выберите корректный тариф из списка";
        }

        sales.add(new SimSale(
                date,
                fullName.trim(),
                series.trim(),
                number.trim(),
                code.trim(),
                cleanPhone,
                tariff,
                PRICES.get(tariff)
        ));
        return null;
    }

    public int countPeriod(List<SimSale> list, String period) {
        if (list == null || list.isEmpty() || period == null) {
            return 0;
        }
        return (int) list.stream().filter(s -> {
            LocalDate d = s.date();
            return switch (period) {
                case "День" -> d.equals(REF_DATE);
                case "Неделя" -> !d.isBefore(LocalDate.of(2026, 11, 27)) && !d.isAfter(REF_DATE);
                case "Месяц" -> d.getYear() == 2026 && d.getMonthValue() == 12;
                case "Год" -> d.getYear() == 2026;
                default -> false;
            };
        }).count();
    }

    public int revenue(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        return list.stream().mapToInt(SimSale::price).sum();
    }

    public String average(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return "—";
        }
        double avg = (double) revenue(list) / list.size();
        return String.format(Locale.US, "%.2f", avg);
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        if (list == null || list.isEmpty() || tariff == null) {
            return 0;
        }
        return list.stream()
                .filter(s -> s.tariff().equals(tariff))
                .mapToInt(SimSale::price)
                .sum();
    }

    public List<String> top3(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        Map<String, Long> counts = list.stream()
                .collect(Collectors.groupingBy(SimSale::tariff, Collectors.counting()));

        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .map(e -> e.getKey() + " — " + e.getValue())
                .toList();
    }

    public int uniqueClients(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        return (int) list.stream()
                .map(s -> s.passportSeries() + "|" + s.passportNumber())
                .distinct()
                .count();
    }
}
