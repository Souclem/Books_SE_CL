package be.isl.books.business;

import be.isl.books.entity.Author;
import be.isl.books.entity.Book;

import java.util.List;
import java.util.Map;

/**
 * Interface du repository pour la gestion des relations livre-auteur.
 * Permet d'associer, dissocier et rechercher les auteurs et livres liés.
 * @author lonne
 */
public interface IBookAuthorRepository {

    /**
     * Liste les livres associés à un auteur.
     * @param authorId id de l'auteur
     * @return map livre -> liste d'auteurs
     */
    Map<Book, List<Author>> listBooksByAuthor(int authorId);

    /**
     * Ajoute un auteur à un livre.
     * @param bookId id du livre
     * @param authorId id de l'auteur
     */
    void addAuthorToBook(int bookId, int authorId);

    /**
     * Vérifie si un auteur est associé à un livre.
     * @param bookId id du livre
     * @param authorId id de l'auteur
     * @return true si l'auteur est dans le livre, false sinon
     */
    boolean isAuthorInBook(int bookId, int authorId);

    /**
     * Supprime l'association entre un auteur et un livre.
     * @param idBook id du livre
     * @param idAuthor id de l'auteur
     */
    void deleteAuthorFromBook(int idBook, int idAuthor);

    /**
     * Retourne la liste des auteurs d'un livre.
     * @param bookId id du livre
     * @return liste des auteurs
     */
    List<Author> getAuthorsByBookId(int bookId);

}
