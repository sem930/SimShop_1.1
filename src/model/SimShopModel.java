package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class SimShopModel {

    /** Единственный источник цен; порядок вставки = порядок тарифов в комбобоксах. */
    private static final Map<String, Integer> PRICES = new LinkedHashMap<>();
    static {
        PRICES.put("Старт", 300);
        PRICES.put("Оптимум", 500);
        PRICES.put("Безлим", 900);
        PRICES.put("Премиум", 1500);
    }

    /** Учебная дата зафиксирована заданием; LocalDate.now() не используется нигде. */
    private static final LocalDate STUDY_DATE = LocalDate.of(2026, 12, 3);
    /** «Неделя» — скользящие 7 дней включительно, НЕ календарная пн–вс. */
    private static final LocalDate WEEK_START = STUDY_DATE.minusDays(6); // 27.11.2026

    private static final String SEED = """
        03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Безлим
        03.12.2026; Иван Петров; 4512; 234567; 450-002; +79121234568; Старт
        03.12.2026; Ольга Иванова; 4513; 345678; 450-003; +79031112233; Оптимум
        01.12.2026; Пётр Соколов; 4513; 456789; 450-004; +79031112234; Премиум
        28.11.2026; Мария Лебедева; 4514; 567890; 450-005; +79129998877; Безлим
        27.11.2026; Дмитрий Ким; 4514; 678901; 450-006; +79035556677; Старт
        20.11.2026; Сергей Волков; 4515; 789012; 450-007; +79261112233; Оптимум
        15.10.2026; Елена Морозова; 4515; 890123; 450-008; +79261112234; Безлим
        05.03.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234569; Премиум
        12.12.2025; Иван Петров; 4512; 234567; 450-002; +79121234570; Старт
        02.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112233; Оптимум
        03.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112234; Безлим
        """;

    public SimShopModel() {
        seed();
    }

    /** Seed идёт через tryAdd — тот же конвейер, что и пользовательский ввод. */
    private void seed() {
        for (String line : SEED.lines().toList()) {
            if (line.isBlank()) continue;
            String[] p = line.split(";");
            if (p.length != 7) throw new IllegalStateException("Битая строка seed: " + line);
            // порядок tryAdd: ФИО, серия, номер, код, телефон, дата, тариф; трим делает сам tryAdd
            String err = tryAdd(p[1], p[2], p[3], p[4], p[5], p[0], p[6]);
            if (err != null) throw new IllegalStateException("Seed отклонён (" + err + "): " + line);
        }
    }

    private final List<SimSale> journal = new ArrayList<>();

    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        String name  = trimOrEmpty(fullName);
        String ser   = trimOrEmpty(series);
        String num   = trimOrEmpty(number);
        String dep   = trimOrEmpty(code);
        String tel   = trimOrEmpty(phone);
        String dateS = trimOrEmpty(dateText);
        String tar   = trimOrEmpty(tariff);

        if (!Validators.isValidFullName(name))      return "ФИО: минимум два слова из букв";
        if (!Validators.isValidPassportSeries(ser)) return "Серия паспорта: ровно 4 цифры";
        if (!Validators.isValidPassportNumber(num)) return "Номер паспорта: ровно 6 цифр";
        if (!Validators.isValidDepartmentCode(dep)) return "Код подразделения: формат 000-000";
        if (!Validators.isValidPhone(tel))          return "Телефон: формат +7 и 10 цифр";

        // Дубль — по ВСЕМУ журналу, не по отфильтрованной выборке.
        if (journal.stream().anyMatch(s -> s.phone().equals(tel)))
            return "Телефон: номер уже оформлен";

        // Дата: те же константы, что в isValidDate, но раздельно — ради точного текста;
        // заодно сразу получаем LocalDate, без повторного парсинга.
        if (!Validators.DATE_FORMAT.matcher(dateS).matches())
            return "Дата: формат ДД.ММ.ГГГГ";
        LocalDate date;
        try {
            date = LocalDate.parse(dateS, Validators.DATE_STRICT);
        } catch (DateTimeParseException e) {
            return "Дата: такой даты не существует";
        }

        if (!PRICES.containsKey(tar)) return "Тариф: выберите из списка";

        journal.add(new SimSale(date, name, ser, num, dep, tel, tar, PRICES.get(tar)));
        return null;
    }

    private static String trimOrEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    /** Единственное место, где аналитика «видит» журнал. Возвращает неизменяемый снапшот, никогда null. */
    public List<SimSale> filtered(String tariff, String nameQuery) {
        String t = tariff == null ? "Все" : tariff;
        String q = nameQuery == null ? "" : nameQuery.toLowerCase(Locale.ROOT);
        return journal.stream()
                .filter(s -> "Все".equals(t) || s.tariff().equals(t))
                .filter(s -> q.isEmpty() || s.fullName().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    public int countPeriod(List<SimSale> list, String period) {
        if (list == null || period == null) return 0;
        int n = 0;
        for (SimSale s : list) {
            LocalDate d = s.date();
            boolean hit = switch (period) {
                case "День"   -> d.equals(STUDY_DATE);
                case "Неделя" -> !d.isBefore(WEEK_START) && !d.isAfter(STUDY_DATE); // границы включительно
                case "Месяц"  -> d.getYear() == STUDY_DATE.getYear() && d.getMonth() == STUDY_DATE.getMonth();
                case "Год"    -> d.getYear() == STUDY_DATE.getYear();
                default       -> false; // неизвестный период -> 0
            };
            if (hit) n++;
        }
        return n;
    }

    public int revenue(List<SimSale> list) {
        return list == null ? 0 : list.stream().mapToInt(SimSale::price).sum();
    }

    public String average(List<SimSale> list) {
        if (list == null || list.isEmpty()) return "—"; // проверка ДО деления: никакого NaN
        return String.format(Locale.ROOT, "%.2f", revenue(list) / (double) list.size());
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        if (list == null || tariff == null) return 0;
        return list.stream()
                .filter(s -> tariff.equals(s.tariff()))
                .mapToInt(SimSale::price)
                .sum();
    }

    public List<String> top3(List<SimSale> list) {
        if (list == null || list.isEmpty()) return List.of();
        Map<String, Integer> counts = new HashMap<>();
        for (SimSale s : list) counts.merge(s.tariff(), 1, Integer::sum);
        return counts.entrySet().stream()
                .sorted((a, b) -> {
                    int c = Integer.compare(b.getValue(), a.getValue()); // убывание числа
                    return c != 0 ? c : a.getKey().compareTo(b.getKey()); // равенство -> алфавит тарифа
                })
                .limit(3)
                .map(e -> e.getKey() + " — " + e.getValue()) // U+2014, пробелы как в контракте
                .toList();
    }

    public int uniqueClients(List<SimSale> list) {
        if (list == null || list.isEmpty()) return 0;
        Set<String> keys = new HashSet<>();
        for (SimSale s : list) keys.add(s.passportSeries() + "-" + s.passportNumber());
        return keys.size();
    }
}