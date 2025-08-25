/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package be.isl.books.business.psqlDb;

import be.isl.books.business.IBookRepository;
import be.isl.books.entity.Book;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Repository pour la gestion des livres en base de données.
 * @author lonne
 */
public class BookRepository implements IBookRepository {

    private final Connection conn;

    /**
     * Constructeur du repository livre.
     * @param conn connexion JDBC
     */
    public BookRepository(Connection conn) {
        this.conn = conn;
    }

    /**
     * Recherche des livres selon des critères.
     * @param criteria map de critères (champ, valeur)
     * @return liste des livres correspondants
     */
    @Override
    public List<Book> searchByCriteria(Map<Field, String> criteria) {
        return DatabaseUtil.searchByCriteria(conn, Book.class, criteria);
    }

    /**
     * Retourne tous les livres.
     * @return liste des livres
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public List<Book> getAllBooks() throws SQLException {
        return DatabaseUtil.getAll(conn, Book.class);
    }

    /**
     * Insère un livre en base.
     * @param book le livre à insérer
     */
    @Override
    public void insert(Book book) {
        try {
            DatabaseUtil.insert(conn, book);
        } catch (SQLException e) {
            System.err.println("Error inserting book: " + e.getMessage());
        }
    }

    /**
     * Met à jour un champ d'un livre.
     * @param bookId id du livre
     * @param key champ à modifier
     * @param value nouvelle valeur
     */
    @Override
    public void update(int bookId, Field key, Object value) {
        try {
            DatabaseUtil.update(conn, bookId, key, value);
        } catch (SQLException e) {
            System.err.println("Error updating book: " + e.getMessage());
        }
    }

    /**
     * Supprime un livre par son id.
     * @param bookId id du livre à supprimer
     */
    @Override
    public void deleteBook(int bookId) {
        try {
            DatabaseUtil.delete(conn, Book.class, bookId);
        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
        }
    }

    /**
     * Recherche des livres par nom et date de naissance de l'auteur.
     * @param firstName prénom de l'auteur
     * @param lastName nom de l'auteur
     * @param birthDateStr date de naissance de l'auteur (yyyy-MM-dd)
     * @return liste des livres correspondants
     */
    @Override
    public List<Book> searchBooksByAuthorNameAndBirthDate(String firstName, String lastName, String birthDateStr) {
        //fait la reqeuet ici, on ne passe pas par DatabaseUtil
        String sql = "SELECT b.* FROM book b " +
                     "JOIN book_author ba ON b.book_id = ba.book_id " +
                        "JOIN author a ON ba.author_id = a.author_id ";
        String whereClause = "WHERE 1=1 ";
        if (firstName != null && !firstName.isEmpty()) {
            whereClause += "AND a.first_name ILIKE ? ";
        }
        if (lastName != null && !lastName.isEmpty()) {
            whereClause += "AND a.last_name ILIKE ? ";
        }
        if (birthDateStr != null && !birthDateStr.isEmpty()) {
            whereClause += "AND a.date_of_birth= ? ";
        }
        sql += whereClause;
        try (var pstmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (firstName != null && !firstName.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + firstName + "%");
            }
            if (lastName != null && !lastName.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + lastName + "%");
            }
            if (birthDateStr != null && !birthDateStr.isEmpty()) {
                pstmt.setDate(paramIndex++, java.sql.Date.valueOf(birthDateStr));
            }
            var rs = pstmt.executeQuery();
            return DatabaseUtil.mapResultSetToEntityList(rs, Book.class);
        } catch (SQLException e) {
            System.err.println("Error searching books by author name and birth date: " + e.getMessage());
            return List.of();
        }
    }

}
