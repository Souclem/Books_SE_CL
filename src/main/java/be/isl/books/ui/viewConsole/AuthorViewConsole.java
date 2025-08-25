package be.isl.books.ui.viewConsole;

import be.isl.books.entity.Author;
import be.isl.books.entity.Book;
import be.isl.books.ui.IAuthorView;
import be.isl.books.util.ViewUtil;
import be.isl.books.viewmodel.AuthorViewModel;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;


public class AuthorViewConsole implements IAuthorView {

    private final AuthorViewModel model;
    private final Field pkField;

    public AuthorViewConsole(AuthorViewModel model) {
        this.model = model;
        pkField = ViewUtil.getPrimaryKeyField(Author.class);
    }

    @Override
    public void start()  {
        List<String> options = List.of(
                "Voir tous les auteurs",//OK
                "Rechercher un auteur avec critères",//OK
                "Voir les livres d'un auteur",//OK
                "Lié un livre à un auteur",
                "Delié un livre d'un auteur",
                "Insérer un auteur",//OK
                "Modifier un auteur ",//OK
                "Supprimer un auteur "
        );
        int choice=0;
        do {
            choice = ConsoleUtil.askMenuChoice("Gestion des auteurs", options);
            switch (choice) {
                case 1 -> displayAllAuthors();
                case 2 -> searchAuthor();
                case 3 -> displayBooksByAuthor();
                case 4 -> addBookToAuthor();
                case 5 -> deleteBookFromAuthor();
                case 6 -> insert();
                case 7 -> modifyAuthor();
                case 8 -> deleteAuthor();
            }
        } while( choice != 0);
    }

    public void displayAllAuthors() {
        List<Author> authors = model.getAllAuthors();
        for (Author author : authors) {
            System.out.printf(author.toString());
        }
    }

    private void searchAuthor() {
        Map<Field, String> criteria = FormHelper.askSearchCriteria(Author.class, "Rechercher un auteur par critères");
        List<Author> authors = model.searchByCriteria(criteria);
        ConsoleUtil.displayEntitiesTable(authors);
    }

    private void displayBooksByAuthor() {
        displayAllAuthors();
        int idAuthor = FormHelper.askInt("Entrez l'ID de l'auteur pour voir ses livres :");
        //affiche la map de chaque livre et ses auteurs
        Map<Book, List<Author>> booksByAuthor = model.getBooksByAuthor(idAuthor);
        if (booksByAuthor == null || booksByAuthor.isEmpty()) {
            System.out.println("📭\n Aucun livre trouvé pour cet auteur ou cet id d'auteur existe pas.\n");
        }
        else {
            System.out.println("📚==== Livres de l'auteur avec ID " + idAuthor + ":  ====\n");

            //affiche le resultat sans utiliser la fonction displayEntitiesTable
            for (Map.Entry<Book, List<Author>> entry : booksByAuthor.entrySet()) {
                Book book = entry.getKey();
                List<Author> authors = entry.getValue();
                System.out.printf("Livre : %s (ID: %d)\n", book.getTitle(), book.getId());
                System.out.println("Auteur(s):");
                for (Author author : authors) {
                    System.out.printf(" - %s %s (ID: %d)\n", author.getFirstName(), author.getLastName(), author.getId());
                }
                System.out.println("-----------------------------");
            }
        }
    }

    private void addBookToAuthor() {
        bookToAuthor(true);
    }

    private void deleteBookFromAuthor() {
        bookToAuthor(false);
    }

    public void insert() {
        Author author = FormHelper.askFormFromUser(Author.class, "Insérer un auteur");
        model.insert(author);
    }

    private void modifyAuthor()  {
        displayAllAuthors();
        int idAuthor = FormHelper.askInt("Entrez l'ID de l'auteur à modifier :");
        List<Author> authors = model.searchByCriteria(Map.of(pkField, String.valueOf(idAuthor)));
        if (authors.isEmpty()) {
            System.out.println("📭 Aucun auteur trouvé avec cet ID.");
        } else {
            Author author = authors.getFirst();
            System.out.println("Auteur trouvé : " + author.getFirstName() + " " + author.getLastName());
            Map.Entry<Field, Object> updatableFields = FormHelper.askFieldToUpdate(Author.class);
            model.updateAuthor(author.getId(), updatableFields.getKey(), updatableFields.getValue());
            System.out.println("Auteur mis à jour avec succès !");
        }
    }

    private void deleteAuthor() {
        displayAllAuthors();
        int idAuthor = FormHelper.askInt("Entrez l'ID de l'auteur à supprimer :");
        List<Author> authors = model.searchByCriteria(Map.of(pkField, String.valueOf(idAuthor)));
        if (authors.isEmpty()) {
            System.out.println("📭 Aucun auteur trouvé avec cet ID.");
        } else {
            model.deleteAuthor(idAuthor);
            System.out.println("Auteur supprimé avec succès !");
        }
    }

    // --- Méthodes privées utilitaires ---

    private void bookToAuthor(boolean add) {
        List<Author> authors;
        int idAuthor;
        do {
            idAuthor = FormHelper.askInt("Entrez l'ID de l'auteur " + (add ? "auquel vous voulez ajouter" : "duquel vous voulez supprimer") + " un livre :");
            authors = model.searchByCriteria(Map.of(pkField, String.valueOf(idAuthor)));
            if (authors.isEmpty()) {
                System.out.println("📭 Aucun auteur trouvé avec cet ID. Veuillez réessayer.");
            }
        } while (authors.isEmpty());

        List<Book> books;
        int idBook;
        do {
            idBook = FormHelper.askInt("Entrez l'ID du livre que vous voulez " + (add ? "ajouter à" : "supprimer de") + " l'auteur " + authors.getFirst().getFirstName() + " " + authors.getFirst().getLastName() + " :");
            books = model.searchByCriteriaOnBook(Map.of(ViewUtil.getPrimaryKeyField(Book.class), String.valueOf(idBook)));
            if (books.isEmpty()) {
                System.out.println("📭 Aucun livre trouvé avec cet ID. Veuillez réessayer.");
            }
        } while (books.isEmpty());

        if (add) {
            if (model.isBookAlreadyInAuthor(idAuthor, idBook)) {
                System.out.println("📭 Le livre est déjà associé à cet auteur.");
            } else {
                model.addBookToAuthor(idAuthor, idBook);
                System.out.println("Livre ajouté à l'auteur avec succès !");
            }
        } else {
            if (!model.isBookAlreadyInAuthor(idAuthor, idBook)) {
                System.out.println("📭 Ce livre n'est pas associé à cet auteur.");
            } else {
                model.deleteBookFromAuthor(idAuthor, idBook);
                System.out.println("Livre supprimé de l'auteur avec succès !");
            }
        }
    }
}
