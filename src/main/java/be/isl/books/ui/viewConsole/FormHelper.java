package be.isl.books.ui.viewConsole;

import be.isl.books.entity.IEntity;
import be.isl.books.util.ColumnDB;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

import static be.isl.books.util.FormatterUtil.*;


public class FormHelper {

    private static final Scanner scanner = new Scanner(System.in);

    public static <T extends IEntity> T askFormFromUser(Class<T> clazz, String title) {
        System.out.println("\n=== " + title + " ===");
        try {
            T instance = clazz.getDeclaredConstructor().newInstance();

            for (Field field : clazz.getDeclaredFields()) {
                ColumnDB annotation = field.getAnnotation(ColumnDB.class);
                if (annotation == null || !annotation.insertable()) continue;

                askFieldValue(field, annotation, instance);
            }
            return instance;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du remplissage du formulaire", e);
        }
    }

    private static <T> void askFieldValue(Field field, ColumnDB annotation, T instance) throws IllegalAccessException {
        boolean nullable = annotation.nullable();
        String fieldName = field.getName();
        Class<?> type = field.getType();
        field.setAccessible(true);

        while (true) {
            printFieldPrompt(fieldName, type, nullable);
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                if (nullable) {
                    field.set(instance, null);
                    break;
                } else {
                    System.out.println("⚠️ Ce champ est obligatoire.");
                    continue;
                }
            }

            try {
                Object value = convertFromStringToType(type,input);
                field.set(instance, value);
                break;
            } catch (Exception e) {
                System.out.println("❌ Erreur de format. Réessayez.");
            }
        }
    }

    private static String getFieldHint(Class<?> type, boolean isSearch) {
        if (type == String.class) return isSearch ? " (contient, insensible à la casse)" : "";
        if (type == Boolean.class || type == boolean.class) return " (true ou false)";
        if (Number.class.isAssignableFrom(type) || type.isPrimitive()) return isSearch ? " (>, < ou =)" : "";
        if (type == LocalDate.class) return isSearch ? " (>, < ou = avec format AAAA-MM-JJ)" : " (format attendu : AAAA-MM-JJ)";
        if (type == LocalDateTime.class) return isSearch ? " (>, < ou = avec format AAAA-MM-JJTHH:MM:SS)" : " (format attendu : AAAA-MM-JJTHH:MM:SS)";
        return "";
    }

    private static void printFieldPrompt(String fieldName, Class<?> type, boolean nullable) {
        String hint = getFieldHint(type, false);
        System.out.print("Entrez " + fieldName + (nullable ? " (optionnel)" : "") + hint + " : ");
    }


    public static <T extends IEntity> Map<Field, String> askSearchCriteria(Class<T> clazz, String title) {
        System.out.println("\n=== Critères de recherche : " + title + " ===");
        Map<Field, String> criteria = new HashMap<>();

        for (Field field : clazz.getDeclaredFields()) {
            ColumnDB annotation = field.getAnnotation(ColumnDB.class);
            if (annotation == null || !annotation.insertable()) continue;

            field.setAccessible(true);
            String fieldName = field.getName();
            Class<?> type = field.getType();

            String hint = getFieldHint(type, true);

            String input = askSearchInputForField(fieldName, type, hint);
            if (!input.isEmpty()) {
                criteria.put(field, input);
            }
        }
        return criteria;
    }

    // Correction de la déclaration de la méthode
    private static String askSearchInputForField(String fieldName, Class<?> type, String hint) {
        while (true) {
            System.out.print("- " + fieldName + hint + " : ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return "";

            String core = input.replaceFirst("^[><=]", "").trim();

            if (isValidStringForType(type, core)) {
                return input;
            } else {
                System.out.println("❌ Format invalide pour " + fieldName + ". Réessayez.");
            }
        }
    }

    public static int askInt(String prompt) {
        int value;
        boolean valid = false;
        do {
            System.out.print(prompt + " : ");
            String input = scanner.nextLine().trim();
            try {
                value = Integer.parseInt(input);
                valid = true;
            } catch (NumberFormatException e) {
                System.out.println("❌ Veuillez entrer un nombre entier valide.");
                value = -1;
            }
        } while (!valid);
        return value;
    }

    public static Map.Entry<Field, Object> askFieldToUpdate(Class<? extends IEntity> clazz) {
        Field[] allFields = clazz.getDeclaredFields();
        // Filtrer uniquement les champs modifiables (insertable = true)
        List<Field> modifiableFields = new ArrayList<>();
        for (Field f : allFields) {
            ColumnDB annotation = f.getAnnotation(ColumnDB.class);
            if (annotation != null && annotation.insertable()) {
                modifiableFields.add(f);
            }
        }
        if (modifiableFields.isEmpty()) {
            System.out.println("Aucun champ modifiable disponible dans cette table.");
            return null;
        }
        Field field;
        if (modifiableFields.size() == 1) {
            field = modifiableFields.getFirst();
            System.out.println("Seul le champ '" + field.getName() + "' est modifiable.");
        } else {
            System.out.println("Quel champ souhaitez-vous modifier ?");
            for (int i = 0; i < modifiableFields.size(); i++) {
                System.out.println((i + 1) + ". " + modifiableFields.get(i).getName());
            }
            int choice;
            while (true) {
                choice = askInt("Entrez le numéro du champ");
                if (choice >= 1 && choice <= modifiableFields.size()) break;
                System.out.println("❌ Numéro invalide. Réessayez.");
            }
            field = modifiableFields.get(choice - 1);
        }
        field.setAccessible(true);
        ColumnDB annotation = field.getAnnotation(ColumnDB.class);
        boolean nullable = annotation != null && annotation.nullable();
        Object value;
        while (true) {
            // Utilise printFieldPrompt pour afficher le format attendu
            printFieldPrompt("nouvelle valeur pour " + field.getName(), field.getType(), nullable);
            String valInput = scanner.nextLine().trim();
            if (valInput.isEmpty()) {
                if (nullable) {
                    value = null;
                    break;
                } else {
                    System.out.println("❌ Ce champ ne peut pas être vide. Veuillez entrer une valeur.");
                    continue;
                }
            }
            try {
                value = convertFromStringToType(field.getType(), valInput);
                break;
            } catch (Exception e) {
                System.out.println("❌ Format invalide pour " + field.getName() + ". Réessayez.");
            }
        }
        return Map.entry(field, value);
    }

    public static String askString(String s) {
        System.out.print(s + " : ");
        return scanner.nextLine().trim();
    }
}
