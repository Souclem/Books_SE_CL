package be.isl.books.ui.viewConsole;

import be.isl.books.entity.Publisher;
import be.isl.books.entity.Book;
import be.isl.books.ui.IPublisherView;
import be.isl.books.util.ViewUtil;
import be.isl.books.viewmodel.PublisherViewModel;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

public class PublisherViewConsole implements IPublisherView {

    private final PublisherViewModel model;
    private final Field pkField;

    public PublisherViewConsole(PublisherViewModel model) {
        this.model = model;
        pkField = ViewUtil.getPrimaryKeyField(Publisher.class);
    }

    @Override
    public void start() {
        List<String> options = List.of(
                "Voir tous les éditeurs",
                "Rechercher un éditeur",
                "Voir les livres d'un éditeur",
                "Lier un livre à un éditeur",
                "Délier un livre d'un éditeur",
                "Insérer un éditeur",
                "Modifier un éditeur",
                "Supprimer un éditeur (à venir)"
        );
        int choice = 0;
        do {
            choice = ConsoleUtil.askMenuChoice("Gestion des éditeurs", options);
            switch (choice) {
              case 1 -> displayAllPublishers(); // ok
              case 2 -> searchPublisher(); // ok
              case 3 -> displayBooksByPublisher(); // ok
              case 4 -> linkBookToPublisher();
              case 5 -> unlinkBookFromPublisher();
              case 6 -> insertPublisher(); // ok
              case 7 -> modifyPublisher(); // ok
              case 8 -> deletePublisher(); // ok
            }
        } while (choice != 0);
    }

    public void displayAllPublishers() {
        List<Publisher> publishers = model.getAllPublishers();
        ConsoleUtil.displayEntitiesTable(publishers);
    }

    private void searchPublisher() {
        Map<Field, String> criteria = FormHelper.askSearchCriteria(Publisher.class, "Rechercher un éditeur par critères");
        List<Publisher> publishers = model.searchByCriteria(criteria);
        ConsoleUtil.displayEntitiesTable(publishers);
    }

    private void displayBooksByPublisher() {
        displayAllPublishers();
        int idPublisher = FormHelper.askInt("Entrez l'ID de l'éditeur pour voir ses livres :");
        List<Book> books = model.getBooksByPublisher(idPublisher);
        if (books == null || books.isEmpty()) {
            System.out.println("📭 Aucun livre trouvé pour cet éditeur.");
        } else {
            System.out.println("Livres de l'éditeur :");
            for (Book book : books) {
                System.out.printf("ID: %d, Titre: %s%n", book.getId(), book.getTitle());
            }
        }
    }

    private void linkBookToPublisher() {
        // Récupère tous les livres et éditeurs
        List<Book> books = model.getAllBooks();
        List<Publisher> publishers = model.getAllPublishers();

        // Vérifie qu'il y a au moins un livre et un éditeur
        if (books.isEmpty()) {
            System.out.println("Aucun livre disponible pour lier.");
            return;
        }
        if (publishers.isEmpty()) {
            System.out.println("Aucun éditeur disponible pour lier.");
            return;
        }

        // Affiche les éditeurs
        ConsoleUtil.displayEntitiesTable(publishers);
        int idPublisher = askValidPublisherId(publishers, "Entrez l'ID de l'éditeur auquel vous voulez lier un livre :");

        // Affiche tous les livres
        displayBooks(books);
        int idBook = askValidBookId(books, "Entrez l'ID du livre à lier à cet éditeur :");

        model.addBookToPublisher(idPublisher, idBook);
        System.out.println("Livre lié à l'éditeur avec succès !");
    }

    private void unlinkBookFromPublisher() {
        // Récupère tous les éditeurs
        List<Publisher> publishers = model.getAllPublishers();
        ConsoleUtil.displayEntitiesTable(publishers);
        int idPublisher = askValidPublisherId(publishers, "Entrez l'ID de l'éditeur duquel vous voulez délier un livre :");

        // Récupère et affiche les livres liés à cet éditeur
        List<Book> booksLinked = model.getBooksByPublisher(idPublisher);
        if (booksLinked.isEmpty()) {
            System.out.println("Impossible de délier : cet éditeur ne possède aucun livre lié.");
            return;
        }
        displayBooks(booksLinked);
        int idBook = askValidBookId(booksLinked, "Entrez l'ID du livre à délier de cet éditeur :");

        model.deleteBookFromPublisher(idPublisher, idBook);
        System.out.println("Livre délié de l'éditeur avec succès !");
    }

    // --- Méthodes utilitaires d'affichage et de sélection ---


    private void displayBooks(List<Book> books) {
        System.out.println("\nListe des livres :");
        for (Book book : books) {
            System.out.printf("ID: %d, Titre: %s%n", book.getId(), book.getTitle());
        }
    }

    private int askValidPublisherId(List<Publisher> publishers, String prompt) {
        int id;
        while (true) {
            id = FormHelper.askInt(prompt);
            int finalId = id;
            boolean exists = publishers.stream().anyMatch(p -> p.getId() == finalId);
            if (exists) break;
            System.out.println("📭 Aucun éditeur trouvé avec cet ID. Veuillez réessayer.");
        }
        return id;
    }

    private int askValidBookId(List<Book> books, String prompt) {
        int id;
        while (true) {
            id = FormHelper.askInt(prompt);
            int finalId = id;
            boolean exists = books.stream().anyMatch(b -> b.getId() == finalId);
            if (exists) break;
            System.out.println("📭 Aucun livre trouvé avec cet ID dans la liste. Veuillez réessayer.");
        }
        return id;
    }

    private void insertPublisher() {
        Publisher publisher = FormHelper.askFormFromUser(Publisher.class, "Insérer un éditeur");
        model.insert(publisher);
    }

    private void modifyPublisher() {
        displayAllPublishers();
        int idPublisher = FormHelper.askInt("Entrez l'ID de l'éditeur à modifier :");
        List<Publisher> publishers = model.searchByCriteria(Map.of(pkField, String.valueOf(idPublisher)));
        if (publishers.isEmpty()) {
            System.out.println("\n Aucun éditeur trouvé avec cet ID.\n");
        } else {
            Publisher publisher = publishers.getFirst();
            System.out.println("\nÉditeur trouvé : " + publisher.getName());
            Map.Entry<Field, Object> updatableFields = FormHelper.askFieldToUpdate(Publisher.class);
            model.updatePublisher(publisher.getId(), updatableFields.getKey(), updatableFields.getValue());
            System.out.println("Éditeur mis à jour avec succès !\n");
        }
    }

    private void deletePublisher() {
        displayAllPublishers();
        int idPublisher = FormHelper.askInt("Entrez l'ID de l'éditeur à supprimer :");
        List<Publisher> publishers = model.searchByCriteria(Map.of(pkField, String.valueOf(idPublisher)));
        if (publishers.isEmpty()) {
            System.out.println("���� Aucun éditeur trouv�� avec cet ID.");
        } else {
            model.deletePublisher(idPublisher);
            System.out.println("Éditeur supprimé avec succès !");
        }
    }
}
