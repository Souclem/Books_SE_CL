package be.isl.books.ui.viewConsole;

import be.isl.books.entity.IEntity;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function; // Ajout de l'import

public class ConsoleUtil {

    private static final Scanner scanner = new Scanner(System.in);

    public static void displayMenu(String title, List<String> options) {
        System.out.println("\n=== " + title + " ===");
        System.out.println("0. Retour");
        for (int i = 0; i < options.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, options.get(i));
        }
    }

    public static int askMenuChoice(String title, List<String> options) {
        displayMenu(title, options);
        int choice = -1;
        do {
            System.out.print("👉 Votre choix (0-" + options.size() + ") : ");
            String input = scanner.nextLine();
            try {
                choice = Integer.parseInt(input);
                if (choice < 0 || choice > options.size()) {
                    System.out.println("❌ Choix invalide.");
                    choice = -1;
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Veuillez entrer un nombre valide.");
            }
        } while (choice == -1);

        return choice;
    }
    //fonction qui boucle la methode to string pour afficher les entités
    public static <T extends IEntity> void displayEntitiesTable(List<T> entities) {
        if (entities == null || entities.isEmpty()) {
            System.out.println("📭 Aucun élément trouvé.");
            return;
        }
        for (T entity : entities) {
            System.out.print(entity.toString());
        }
    }
}
