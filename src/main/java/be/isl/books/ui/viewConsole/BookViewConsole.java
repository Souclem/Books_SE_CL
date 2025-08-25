package be.isl.books.ui.viewConsole;

import be.isl.books.entity.Book;
import be.isl.books.entity.Author;
import be.isl.books.ui.IBookView;
import be.isl.books.util.ViewUtil;
import be.isl.books.viewmodel.BookViewModel;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

public class BookViewConsole implements IBookView {

    private final BookViewModel model;
    private final Field pkField;

    public BookViewConsole(BookViewModel model) {
        this.model = model;
        pkField = ViewUtil.getPrimaryKeyField(Book.class);
    }

    @Override
    public void start() {
        List<String> options = List.of(
                "Voir tous les livres",
                "Rechercher un livre avec critères",
                "Rechercher des livres par nom et date de naissance de l'auteur",
                "Voir les auteurs d'un livre",
                "Lier un auteur à un livre",
                "Délier un auteur d'un livre",
                "Insérer un livre",
                "Modifier un livre",
                "Supprimer un livre (à venir)"
        );
        int choice = 0;
        do {
            choice = ConsoleUtil.askMenuChoice("Gestion des livres", options);
            switch (choice) {
                case 1 -> displayAllBooks();
                case 2 -> searchBook();
                case 3 -> searchBooksByAuthorNameAndBirthDate();
                case 4 -> displayAuthorsByBook();
                case 5 -> addAuthorToBook();
                case 6 -> deleteAuthorFromBook();
                case 7 -> insertBook();
                case 8 -> modifyBook();
                case 9 -> deleteBook();
            }
        } while (choice != 0);
    }

    private void displayAuthorsByBook() {
        displayAllBooks();
        int bookId = FormHelper.askInt("Entrez l'ID du livre pour voir ses auteurs :");
        Book book = model.searchByCriteria(Map.of(pkField, String.valueOf(bookId))).stream().findFirst().orElse(null);
        List<Author> authors = model.getAuthorsByBookId(bookId);
        if (book == null) {
            System.out.println("Livre non trouvé.");
            return;
        }
        System.out.println("\nAuteurs du livre : " + book.getTitle());
        if (authors.isEmpty()) {
            System.out.println("Aucun auteur trouvé pour ce livre.");
        }
        else {
            for (Author author : authors) {
                System.out.printf("ID: %d, Nom: %s, Prénom: %s%n", author.getId(), author.getLastName(), author.getFirstName());
            }

        }
    }

    public void searchBook() {
        Map<Field, String> criteria = FormHelper.askSearchCriteria(Book.class,"Rechercher un livre par critères");
        List<Book> books = model.searchByCriteria(criteria);
        ConsoleUtil.displayEntitiesTable(books);
    }

    public void displayAllBooks() {
        List<Book> books = model.getAllBooks();
        ConsoleUtil.displayEntitiesTable(books);
    }

    private void addAuthorToBook() {
        authorToBook(true);
    }

    private void deleteAuthorFromBook() {
        authorToBook(false);
    }

    /**
     * Ajoute ou supprime un auteur à un livre selon le paramètre add.
     * @param add true pour ajouter, false pour supprimer
     */
    private void authorToBook(boolean add) {
        List<Book> books;
        int idBook;
        do {
            idBook = FormHelper.askInt("Entrez l'ID du livre " + (add ? "auquel vous voulez ajouter" : "duquel vous voulez supprimer") + " un auteur :");
            books = model.searchByCriteria(Map.of(pkField, String.valueOf(idBook)));
            if (books.isEmpty()) {
                System.out.println("📭 Aucun livre trouvé avec cet ID. Veuillez réessayer.");
            }
        } while (books.isEmpty());

        List<Author> authors;
        int idAuthor;
        do {
            idAuthor = FormHelper.askInt("Entrez l'ID de l'auteur que vous voulez " + (add ? "ajouter à" : "supprimer de") + " ce livre :");
            authors = model.searchByCriteriaOnAuthor(Map.of(ViewUtil.getPrimaryKeyField(Author.class), String.valueOf(idAuthor)));
            if (authors.isEmpty()) {
                System.out.println("📭 Aucun auteur trouvé avec cet ID. Veuillez réessayer.");
            }
        } while (authors.isEmpty());

        if (add) {
            if (model.isAuthorAlreadyInBook(idBook, idAuthor)) {
                System.out.println("📭 L'auteur est déjà associé à ce livre.");
            } else {
                model.addAuthorToBook(idBook, idAuthor);
                System.out.println("Auteur ajouté au livre avec succès !");
            }
        } else {
            if (!model.isAuthorAlreadyInBook(idBook, idAuthor)) {
                System.out.println("📭 Cet auteur n'est pas associé à ce livre.");
            } else {
                model.deleteAuthorFromBook(idBook, idAuthor);
                System.out.println("Auteur supprimé du livre avec succès !");
            }
        }
    }

    private void insertBook() {
        Book book = FormHelper.askFormFromUser(Book.class, "Insérer un livre");
        model.insert(book);
    }

    private void modifyBook() {
        displayAllBooks();
        int idBook = FormHelper.askInt("Entrez l'ID du livre à modifier :");
        List<Book> books = model.searchByCriteria(Map.of(pkField, String.valueOf(idBook)));
        if (books.isEmpty()) {
            System.out.println("📭 Aucun livre trouvé avec cet ID.");
        } else {
            Book book = books.getFirst();
            System.out.println("Livre trouvé : " + book.getTitle());
            Map.Entry<Field, Object> updatableFields = FormHelper.askFieldToUpdate(Book.class);
            System.out.println("Mise à jour du champ " + updatableFields.getKey().getName() + " avec la valeur : " + updatableFields.getValue());
            model.updateBook(book.getId(), updatableFields.getKey(), updatableFields.getValue());
            System.out.println("Livre mis à jour avec succès !");
        }
    }

    private void deleteBook() {
        displayAllBooks();
        int idBook = FormHelper.askInt("Entrez l'ID du livre à supprimer :");
        List<Book> books = model.searchByCriteria(Map.of(pkField, String.valueOf(idBook)));
        if (books.isEmpty()) {
            System.out.println("📭 Aucun livre trouvé avec cet ID.");
        } else {
            model.deleteBook(idBook);
            System.out.println("Livre supprimé avec succès !");
        }
    }

    private void searchBooksByAuthorNameAndBirthDate() {
        String firstName = FormHelper.askString("Prénom de l'auteur :");
        String lastName = FormHelper.askString("Nom de l'auteur :");
        String birthDateStr = FormHelper.askString("Date de naissance (yyyy-MM-dd) :");
        List<Book> books = model.searchBooksByAuthorNameAndBirthDate(firstName, lastName, birthDateStr);
        ConsoleUtil.displayEntitiesTable(books);
    }

}
