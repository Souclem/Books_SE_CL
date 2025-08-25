package be.isl.books.ui.viewConsole;

import be.isl.books.entity.Book;
import be.isl.books.entity.Comment;
import be.isl.books.ui.ICommentView;
import be.isl.books.util.ViewUtil;
import be.isl.books.viewmodel.CommentViewModel;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

public class CommentViewConsole implements ICommentView {

    private final CommentViewModel model;
    private final Field pkField;

    public CommentViewConsole(CommentViewModel model) {
        this.model = model;
        pkField = ViewUtil.getPrimaryKeyField(Comment.class);
    }

    @Override
    public void start() {
        List<String> options = List.of(
                "Voir tous les commentaires",
                "Rechercher un commentaire par critères",
                "Voir les commentaires d'un livre",
                "Voir les commentaires d'un auteur",
                "Voir les commentaires d'un éditeur",
                "Insérer un commentaire",
                "Modifier un commentaire",
                "Supprimer un commentaire"
        );
        int choice = 0;
        do {
            choice = ConsoleUtil.askMenuChoice("Gestion des commentaires", options);
            switch (choice) {
                case 1 -> displayAllComments();
                case 2 -> searchComment();
                case 3 -> displayCommentsByBook();
                case 4 -> displayCommentsByAuthor();
                case 5 -> displayCommentsByPublisher();
                case 6 -> insertComment();
                case 7 -> modifyComment();
                case 8 -> deleteComment();
            }
        } while (choice != 0);
    }

    public void displayAllComments() {
        List<Comment> comments = model.getAllComments();
        ConsoleUtil.displayEntitiesTable(comments);
    }

    private void displayCommentsByBook() {
        List<Book> books = model.getAllBooks();

        int idBook = FormHelper.askInt("Entrez l'ID du livre dont vous voulez voir les commentaires :");
        List<Comment> comments = model.searchByCriteria(Map.of(pkField, String.valueOf(idBook)));
        ConsoleUtil.displayEntitiesTable(comments);
    }

    private void displayCommentsByAuthor() {
        int idAuthor = FormHelper.askInt("Entrez l'ID de l'auteur dont vous voulez voir les commentaires :");
        List<Comment> comments = model.getCommentsByAuthor(idAuthor);
        ConsoleUtil.displayEntitiesTable(comments);
    }

    private void displayCommentsByPublisher() {
        int idPublisher = FormHelper.askInt("Entrez l'ID de l'éditeur dont vous voulez voir les commentaires :");
        List<Comment> comments = model.getCommentsByPublisher(idPublisher);
        ConsoleUtil.displayEntitiesTable(comments);
    }

    private void insertComment() {
        Comment comment = FormHelper.askFormFromUser(Comment.class, "Insérer un commentaire");
        model.insert(comment);
    }

    private void modifyComment() {
        displayAllComments();
        int idComment = FormHelper.askInt("Entrez l'ID du commentaire à modifier :");
        List<Comment> comments = model.searchByCriteria(Map.of(pkField, String.valueOf(idComment)));
        if (comments.isEmpty()) {
            System.out.println("📭 Aucun commentaire trouvé avec cet ID.");
        } else {
            Comment comment = comments.get(0);
            System.out.println("Commentaire trouvé : " + comment.getComment());
            Map.Entry<Field, Object> updatableFields = FormHelper.askFieldToUpdate(Comment.class);
            model.updateComment(comment.getId(), updatableFields.getKey(), updatableFields.getValue());
            System.out.println("Commentaire mis à jour avec succès !");
        }
    }

    private void deleteComment() {
        displayAllComments();
        int idComment = FormHelper.askInt("Entrez l'ID du commentaire à supprimer :");
        List<Comment> comments = model.searchByCriteria(Map.of(pkField, String.valueOf(idComment)));
        if (comments.isEmpty()) {
            System.out.println("📭 Aucun commentaire trouvé avec cet ID.");
        } else {
            model.deleteComment(idComment);
            System.out.println("Commentaire supprimé avec succès !");
        }
    }

    private void searchComment() {
        Map<Field, String> criteria = FormHelper.askSearchCriteria(Comment.class, "Rechercher un commentaire");
        List<Comment> comments = model.searchByCriteria(criteria);
        ConsoleUtil.displayEntitiesTable(comments);
    }
}
