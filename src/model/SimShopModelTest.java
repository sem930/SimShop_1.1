package model;

import java.util.List;

public class SimShopModelTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testInitialControlValues();
        testFilterBezlim();
        testFilterAnna();
        testFilterStart();
        testFilterBezlimAndAnna();
        testEmptySelection();
        testTryAddAndDuplicate();
        testNegativeTryAdd();

        System.out.println("=== SimShopModelTest завершён ===");
        System.out.println("Пройдено: " + passed + " из " + (passed + failed));
        if (failed > 0) {
            System.exit(1);
        }
    }

    // Проверка строки 1 контрольной таблицы (Без фильтров)
    private static void testInitialControlValues() {
        SimShopModel model = new SimShopModel();
        List<SimSale> all = model.filtered("Все", "");

        assertEquals(12, all.size(), "Без фильтров: записей");
        assertEquals(9000, model.revenue(all), "Без фильтров: выручка");
        assertEquals("750.00", model.average(all), "Без фильтров: средний чек");
        assertEquals(4, model.countPeriod(all, "День"), "Без фильтров: День (исправлено с 5 на 4)");
        assertEquals(8, model.countPeriod(all, "Неделя"), "Без фильтров: Неделя");
        assertEquals(6, model.countPeriod(all, "Месяц"), "Без фильтров: Месяц");
        assertEquals(11, model.countPeriod(all, "Год"), "Без фильтров: Год");
        assertEquals(9, model.uniqueClients(all), "Без фильтров: уникальных клиентов по паспорту");
        assertEquals(List.of("Безлим — 4", "Оптимум — 3", "Старт — 3"), model.top3(all), "Без фильтров: Топ-3 с равенством");
    }

    // Проверка строки 2 контрольной таблицы (Тариф Безлим)
    private static void testFilterBezlim() {
        SimShopModel model = new SimShopModel();
        List<SimSale> list = model.filtered("Безлим", "");

        assertEquals(4, list.size(), "Тариф Безлим: записей");
        assertEquals(3600, model.revenue(list), "Тариф Безлим: выручка");
        assertEquals("900.00", model.average(list), "Тариф Безлим: средний чек");
    }

    // Проверка строки 3 контрольной таблицы (ФИО «анна»)
    private static void testFilterAnna() {
        SimShopModel model = new SimShopModel();
        List<SimSale> list = model.filtered("Все", "анна");

        assertEquals(2, list.size(), "ФИО «анна»: записей");
        assertEquals(2400, model.revenue(list), "ФИО «анна»: выручка");
        assertEquals("1200.00", model.average(list), "ФИО «анна»: средний чек");
        assertEquals(1, model.uniqueClients(list), "ФИО «анна»: 1 уникальный клиент при 2 записях");
    }

    // Проверка строки 4 контрольной таблицы (Тариф Старт)
    private static void testFilterStart() {
        SimShopModel model = new SimShopModel();
        List<SimSale> list = model.filtered("Старт", "");

        assertEquals(3, list.size(), "Тариф Старт: записей");
        assertEquals(900, model.revenue(list), "Тариф Старт: выручка");
    }

    // Проверка строки 5 контрольной таблицы (Безлим + «анна»)
    private static void testFilterBezlimAndAnna() {
        SimShopModel model = new SimShopModel();
        List<SimSale> list = model.filtered("Безлим", "анна");

        assertEquals(1, list.size(), "Безлим + «анна»: записей");
        assertEquals(900, model.revenue(list), "Безлим + «анна»: выручка");
    }

    // Проверка строки 6 контрольной таблицы (Пустая выборка «яяяя»)
    private static void testEmptySelection() {
        SimShopModel model = new SimShopModel();
        List<SimSale> list = model.filtered("Все", "яяяя");

        assertEquals(0, list.size(), "Пустая выборка: 0 записей");
        assertEquals("—", model.average(list), "Пустая выборка: прочерк вместо NaN");
    }

    // Проверка успешного добавления и дубля номера телефона
    private static void testTryAddAndDuplicate() {
        SimShopModel model = new SimShopModel();
        String err = model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум");
        assertEquals(null, err, "Добавление корректной записи: ошибок нет");
                assertEquals(13, model.filtered("Все", "").size(), "После добавления: 13 записей");

        String dupErr = model.tryAdd("Тест Тестов", "4599", "999999", "450-099", "+79121234567", "03.12.2026", "Старт");
        assertEquals(true, dupErr != null && !dupErr.isBlank(), "Дубль номера +79121234567: возвращена ошибка");
    }

    // Проверка отклонения невалидных данных
    private static void testNegativeTryAdd() {
        SimShopModel model = new SimShopModel();
        String err = model.tryAdd("Анна1", "4512", "123456", "450-001", "+79998887766", "03.12.2026", "Старт");
        assertEquals(true, err != null && err.toLowerCase().contains("фио"), "Неверное ФИО: ошибка содержит название поля");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        boolean match = (expected == null && actual == null) || (expected != null && expected.equals(actual));
        if (match) {
            passed++;
        } else {
            failed++;
            System.err.println("[FAIL] " + message + " | Ожидалось: " + expected + ", Получено: " + actual);
        }
    }
}