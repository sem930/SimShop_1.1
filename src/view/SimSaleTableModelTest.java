package view;

import model.SimSale;
import java.time.LocalDate;
import java.util.List;

public class SimSaleTableModelTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testTableStructureAndReadOnly();

        System.out.println("=== SimSaleTableModelTest завершён ===");
        System.out.println("Пройдено: " + passed + " из " + (passed + failed));
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testTableStructureAndReadOnly() {
        SimSale sample = new SimSale(
                LocalDate.of(2026, 12, 3),
                "Анна Смирнова",
                "4512",
                "123456",
                "450-001",
                "+79121234567",
                "Безлим",
                900
        );

        SimSaleTableModel tableModel = new SimSaleTableModel();
        // Если у участника A метод обновления списка называется setSales / setData / updateList — подставьте его имя
        tableModel.setSales(List.of(sample));

        assertEquals(7, tableModel.getColumnCount(), "Количество столбцов в таблице равно 7");
        assertEquals(1, tableModel.getRowCount(), "Количество строк равно 1");

        // Проверяем, что ни одну ячейку нельзя отредактировать
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            for (int col = 0; col < tableModel.getColumnCount(); col++) {
                assertEquals(false, tableModel.isCellEditable(row, col),
                        "Ячейка [" + row + "," + col + "] должна быть только для чтения");
            }
        }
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