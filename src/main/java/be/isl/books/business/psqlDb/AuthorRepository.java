package be.isl.books.business.psqlDb;

import be.isl.books.business.IAuthorRepository;
import be.isl.books.entity.Author;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Repository pour la gestion des auteurs en base de données.
 * @author lonne
 */
public class AuthorRepository implements IAuthorRepository {

    private final Connection conn;

    /**
     * Constructeur du repository auteur.
     * @param conn connexion JDBC
     */
    public AuthorRepository(Connection conn) {
        this.conn = conn;
    }

    /**
     * Insère un auteur en base.
     * @param author l'auteur à insérer
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public void insert(Author author) throws SQLException {
        DatabaseUtil.insert(conn, author);
    }

    /**
     * Retourne tous les auteurs.
     * @return liste des auteurs
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public List<Author> getAll() throws SQLException {
        return DatabaseUtil.getAll(conn, Author.class);
    }

    /**
     * Recherche des auteurs selon des critères.
     * @param criteria map de critères (champ, valeur)
     * @return liste des auteurs correspondants
     */
    @Override
    public List<Author> searchByCriteria(Map<Field, String> criteria) {
        return DatabaseUtil.searchByCriteria(conn, Author.class, criteria);
    }

    /**
     * Met à jour un champ d'un auteur.
     * @param authorId id de l'auteur
     * @param key champ à modifier
     * @param value nouvelle valeur
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public void update(int authorId, Field key, Object value) throws SQLException {
        DatabaseUtil.update(conn, authorId, key, value);
    }

    /**
     * Supprime un auteur par son id.
     * @param idAuthor id de l'auteur à supprimer
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public void deleteAuthor(int idAuthor) throws SQLException {
        DatabaseUtil.delete(conn, Author.class, idAuthor);
    }
}
