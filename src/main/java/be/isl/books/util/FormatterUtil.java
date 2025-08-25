package be.isl.books.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.sql.Timestamp;

public class FormatterUtil {
    // Formate un LocalDateTime en "dd/MM/yyyy à HH:mm"
    public static String convertFromLocalDateTimeToString(LocalDateTime dateTime) {
        return (dateTime != null)
                ? dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm"))
                : "N/A";
    }

    // Formate un LocalDateTime en "dd/MM/yyyy"
    public static String convertFromLocalDateToString(LocalDate date) {
        return (date != null)
                ? date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "N/A";
    }

    // Conversion générique String -> type Java (switch compact)
    public static Object convertFromStringToType(Class<?> type, String input) {
        switch (type.getSimpleName()) {
            case "String" -> { return input; }
            case "Integer", "int" -> { return Integer.parseInt(input); }
            case "Float", "float" -> { return Float.parseFloat(input); }
            case "Boolean", "boolean" -> {
                if (!input.equalsIgnoreCase("true") && !input.equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException("Valeur non valide pour un champ booléen");
                }
                return Boolean.parseBoolean(input);
            }
            case "LocalDate" -> { return LocalDate.parse(input); }
            case "LocalDateTime" -> { return LocalDateTime.parse(input); }
            default -> throw new IllegalArgumentException("Type non supporté : " + type.getSimpleName());
        }
    }

    // Conversion JDBC -> type Java attendu (switch compact)
    public static Object convertFromJdbcToType(Class<?> type, Object jdbcValue) {
        if (jdbcValue == null) return null;
        switch (type.getSimpleName()) {
            case "LocalDate" -> {
                if (jdbcValue instanceof java.sql.Date date) return date.toLocalDate();
            }
            case "LocalDateTime" -> {
                if (jdbcValue instanceof Timestamp ts) return ts.toLocalDateTime();
            }
            case "Float", "float" -> {
                if (jdbcValue instanceof Number num) return num.floatValue();
            }
            default -> { return jdbcValue; }
        }
        return jdbcValue;
    }

    /**
     * Vérifie si une chaîne peut être convertie en un type Java donné.
     * @param type le type cible
     * @param input la chaîne à tester
     * @return true si la conversion est possible, false sinon
     */
    public static boolean isValidStringForType(Class<?> type, String input) {
        try {
            switch (type.getSimpleName()) {
                case "String" -> { return true; }
                case "Integer", "int" -> Integer.parseInt(input);
                case "Float", "float" ->  Float.parseFloat(input);
                case "LocalDate" -> LocalDate.parse(input);
                case "LocalDateTime" -> LocalDateTime.parse(input);
                case "Boolean", "boolean" -> {
                    if (!input.equalsIgnoreCase("true") && !input.equalsIgnoreCase("false")) {
                        throw new IllegalArgumentException();
                    }
                }
                default -> { return false; }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
