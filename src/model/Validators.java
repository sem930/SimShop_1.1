package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

public final class Validators {

    private static final String WORD = "[А-Яа-яЁё]+(?:-[А-Яа-яЁё]+)*";

    private static final Pattern FULL_NAME =
            Pattern.compile("^" + WORD + "(?: +" + WORD + ")+$");

    private Validators() { }

    public static boolean isValidFullName(String s) {
        if (s == null || s.isBlank()) return false;
        return FULL_NAME.matcher(s).matches();
    }

    private static final Pattern PASSPORT_SERIES = Pattern.compile("^[0-9]{4}$");

    public static boolean isValidPassportSeries(String s) {
        if (s == null || s.isBlank()) return false;
        return PASSPORT_SERIES.matcher(s).matches();
    }

    private static final Pattern PASSPORT_NUMBER = Pattern.compile("^[0-9]{6}$");

    public static boolean isValidPassportNumber(String s) {
        if (s == null || s.isBlank()) return false;
        return PASSPORT_NUMBER.matcher(s).matches();
    }

    private static final Pattern DEPARTMENT_CODE = Pattern.compile("^[0-9]{3}-[0-9]{3}$");

    public static boolean isValidDepartmentCode(String s) {
        if (s == null || s.isBlank()) return false;
        return DEPARTMENT_CODE.matcher(s).matches();
    }

    private static final Pattern PHONE = Pattern.compile("^\\+7[0-9]{10}$");

    public static boolean isValidPhone(String s) {
        if (s == null || s.isBlank()) return false;
        return PHONE.matcher(s).matches();
    }

    /** ДД.ММ.ГГГГ, строгий резолвер: единственный источник правды и для валидации, и для превращения в LocalDate в модели. */
    static final DateTimeFormatter DATE_STRICT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    /** Шаг 1 — только формат: две цифры, точка, две цифры, точка, четыре цифры. */
    static final Pattern DATE_FORMAT =
            Pattern.compile("^[0-9]{2}\\.[0-9]{2}\\.[0-9]{4}$");

    /** Дата: формат ДД.ММ.ГГГГ и существование в календаре. Никогда не бросает исключений. */
    public static boolean isValidDate(String s) {
        if (s == null || s.isBlank()) return false;
        if (!DATE_FORMAT.matcher(s).matches()) return false;   // формат
        try {
            LocalDate.parse(s, DATE_STRICT);                   // существование
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}