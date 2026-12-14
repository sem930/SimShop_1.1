package model;

public class ValidatorsTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testFullName();
        testPassportSeries();
        testPassportNumber();
        testDepartmentCode();
        testPhone();
        testDate();

        System.out.println("=== ValidatorsTest завершён ===");
        System.out.println("Пройдено: " + passed + " из " + (passed + failed));
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testFullName() {
        // Позитивные
        assertEquals(true, Validators.isValidFullName("Анна Смирнова"), "ФИО: обычное");
        assertEquals(true, Validators.isValidFullName("Анна-Мария Смирнова-Петрова"), "ФИО: двойное через дефис");
        assertEquals(true, Validators.isValidFullName("Иван Иванов Иванович"), "ФИО: три слова");
        // Негативные
        assertEquals(false, Validators.isValidFullName("Анна1"), "ФИО: цифра в имени");
        assertEquals(false, Validators.isValidFullName("Анна"), "ФИО: одно слово");
        assertEquals(false, Validators.isValidFullName("Анна_Смирнова"), "ФИО: нижнее подчёркивание");
        assertEquals(false, Validators.isValidFullName("Анна Смирнова 2"), "ФИО: цифра в конце");
        assertEquals(false, Validators.isValidFullName(""), "ФИО: пустая строка");
        assertEquals(false, Validators.isValidFullName(null), "ФИО: null");
    }

    private static void testPassportSeries() {
        assertEquals(true, Validators.isValidPassportSeries("4512"), "Серия: 4 цифры");
        assertEquals(true, Validators.isValidPassportSeries("0001"), "Серия: с нулями в начале");
        assertEquals(false, Validators.isValidPassportSeries("451"), "Серия: 3 цифры");
        assertEquals(false, Validators.isValidPassportSeries("45123"), "Серия: 5 цифр");
        assertEquals(false, Validators.isValidPassportSeries("45а2"), "Серия: буква внутри");
        assertEquals(false, Validators.isValidPassportSeries("45 12"), "Серия: пробел внутри");
        assertEquals(false, Validators.isValidPassportSeries(""), "Серия: пустая строка");
        assertEquals(false, Validators.isValidPassportSeries(null), "Серия: null");
    }

    private static void testPassportNumber() {
        assertEquals(true, Validators.isValidPassportNumber("123456"), "Номер: 6 цифр");
        assertEquals(true, Validators.isValidPassportNumber("012345"), "Номер: с нулём в начале");
        assertEquals(false, Validators.isValidPassportNumber("12345"), "Номер: 5 цифр");
        assertEquals(false, Validators.isValidPassportNumber("1234567"), "Номер: 7 цифр");
        assertEquals(false, Validators.isValidPassportNumber("12345a"), "Номер: буква в конце");
        assertEquals(false, Validators.isValidPassportNumber(""), "Номер: пустая строка");
        assertEquals(false, Validators.isValidPassportNumber(null), "Номер: null");
    }

    private static void testDepartmentCode() {
        assertEquals(true, Validators.isValidDepartmentCode("450-001"), "Код: корректный 3-3");
        assertEquals(false, Validators.isValidDepartmentCode("450001"), "Код: без дефиса");
        assertEquals(false, Validators.isValidDepartmentCode("45-0001"), "Код: неверный формат 2-4");
        assertEquals(false, Validators.isValidDepartmentCode("450-01"), "Код: неверный формат 3-2");
        assertEquals(false, Validators.isValidDepartmentCode("450-00a"), "Код: буква");
        assertEquals(false, Validators.isValidDepartmentCode(""), "Код: пустая строка");
        assertEquals(false, Validators.isValidDepartmentCode(null), "Код: null");
    }

    private static void testPhone() {
        assertEquals(true, Validators.isValidPhone("+79121234567"), "Телефон: корректный +7 и 10 цифр");
        assertEquals(false, Validators.isValidPhone("89121234567"), "Телефон: начинается с 8");
        assertEquals(false, Validators.isValidPhone("+7912123456"), "Телефон: 9 цифр после +7");
        assertEquals(false, Validators.isValidPhone("+791212345678"), "Телефон: 11 цифр после +7");
        assertEquals(false, Validators.isValidPhone("+7 912 123 45 67"), "Телефон: с пробелами");
        assertEquals(false, Validators.isValidPhone("+7(912)1234567"), "Телефон: со скобками");
        assertEquals(false, Validators.isValidPhone(""), "Телефон: пустая строка");
        assertEquals(false, Validators.isValidPhone(null), "Телефон: null");
    }

    private static void testDate() {
        assertEquals(true, Validators.isValidDate("03.12.2026"), "Дата: корректная");
        assertEquals(true, Validators.isValidDate("29.02.2024"), "Дата: високосный год");
        assertEquals(false, Validators.isValidDate("2026-12-03"), "Дата: формат ГГГГ-ММ-ДД");
        assertEquals(false, Validators.isValidDate("32.12.2026"), "Дата: 32 декабря не существует");
        assertEquals(false, Validators.isValidDate("29.02.2026"), "Дата: 29 февраля невисокосного года");
        assertEquals(false, Validators.isValidDate(""), "Дата: пустая строка");
        assertEquals(false, Validators.isValidDate(null), "Дата: null");
    }

    private static void assertEquals(boolean expected, boolean actual, String message) {
        if (expected == actual) {
            passed++;
        } else {
            failed++;
            System.err.println("[FAIL] " + message + " | Ожидалось: " + expected + ", Получено: " + actual);
        }
    }
}