package model;

import java.util.List;

public class ModelRunner {
    public static void main(String[] args) {
        SimShopModel model = new SimShopModel();
        List<SimSale> all = model.filtered("Все", "");

        System.out.println("Базовая статистика (без фильтров)");
        System.out.println("Записей: " + all.size());
        System.out.println("Выручка: " + model.revenue(all));
        System.out.println("Средний чек: " + model.average(all));
        System.out.println("Уникальных: " + model.uniqueClients(all));

        System.out.println("Периоды");
        System.out.println("День: " + model.countPeriod(all, "День"));
        System.out.println("Неделя: " + model.countPeriod(all, "Неделя"));
        System.out.println("Месяц: " + model.countPeriod(all, "Месяц"));
        System.out.println("Год: " + model.countPeriod(all, "Год"));


        System.out.println("Топ-3 тарифа");
        model.top3(all).forEach(System.out::println);


        System.out.println("Возможные ошибки");
        System.out.println("ФИО с ё: " + model.tryAdd("Валерия Серёгина", "4512", "123456", "450-001", "+79993501122", "03.12.2026", "Старт"));
        System.out.println("ФИО с цифрой: " + model.tryAdd("Анна1", "4512", "123456", "450-001", "+79990001122", "03.12.2026", "Старт"));
        System.out.println("Неверная дата (32.12): " + model.tryAdd("Анна Смирнова", "4512", "123456", "450-001", "+79990001133", "32.12.2026", "Старт"));


        System.out.println("Проверка дубля");
        System.out.println("Дубль номера: " + model.tryAdd("Анна Смирнова", "4512", "123456", "450-001", "+79121234567", "03.12.2026", "Безлим"));

        System.out.println("Пустая выборка");
        List<SimSale> empty = model.filtered("Все", "яяяя");
        System.out.println("Пустая выручка: " + model.revenue(empty));
        System.out.println("Пустой средний: " + model.average(empty));
    }
}