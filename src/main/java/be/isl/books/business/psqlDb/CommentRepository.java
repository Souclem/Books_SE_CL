/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package be.isl.books.business.psqlDb;

import be.isl.books.business.ICommentRepository;
import be.isl.books.entity.Comment;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Repository pour la gestion des commentaires en base de données.
 *
 * @author lonne
 */
public class CommentRepository implements ICommentRepository {

    // Assuming you have a connection object to interact with the database
    private final Connection conn;

    /**
     * Constructeur du repository commentaire.
     *
     * @param conn connexion JDBC
     */
    public CommentRepository(Connection conn) {
        this.conn = conn;
    }

    /**
     * Retourne tous les commentaires.
     *
     * @return liste des commentaires
     */
    @Override
    public List<Comment> getAll() {
        try {
            return DatabaseUtil.getAll(conn, Comment.class);
        } catch (SQLException e) {
            System.err.println("Error retrieving comments: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Recherche des commentaires selon des critères.
     *
     * @param criteria map de critères (champ, valeur)
     * @return liste des commentaires correspondants
     */
    @Override
    public List<Comment> searchByCriteria(Map<Field, String> criteria) {
        for (Map.Entry<Field, String> entry : criteria.entrySet()) {
            System.out.println("Field: " + entry.getKey().getName() + ", Value: " + entry.getValue());
        }
        return DatabaseUtil.searchByCriteria(conn, Comment.class, criteria);
    }

    /**
     * Insère un commentaire en base.
     *
     * @param comment le commentaire à insérer
     */
    @Override
    public void insert(Comment comment) {
        try {
            // Vérification que l'id du livre existe
            List<Integer> bookIds = DatabaseUtil.getAll(conn, be.isl.books.entity.Book.class)
                    .stream()
                    .map(be.isl.books.entity.Book::getId)
                    .toList();
            if (!bookIds.contains(comment.getBookId())) {
                throw new IllegalArgumentException("Erreur : l'ID du livre associé au commentaire n'existe pas.");
            }
            DatabaseUtil.insert(conn, comment);
        } catch (SQLException e) {
            System.err.println("Error inserting comment: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * Met à jour un champ d'un commentaire.
     *
     * @param commentId id du commentaire
     * @param key       champ à modifier
     * @param value     nouvelle valeur
     */
    @Override
    public void update(int commentId, Field key, Object value) {
        try {
            DatabaseUtil.update(conn, commentId, key, value);
        } catch (SQLException e) {
            System.err.println("Error updating comment: " + e.getMessage());
        }
    }

    /**
     * Supprime un commentaire par son id.
     *
     * @param commentId id du commentaire à supprimer
     */
    @Override
    public void deleteComment(int commentId) {
        try {
            DatabaseUtil.delete(conn, Comment.class, commentId);
        } catch (SQLException e) {
            System.err.println("Error deleting comment: " + e.getMessage());
        }
    }


    /**
     * Retourne les commentaires associés à un auteur.
     *
     * @param idAuthor id de l'auteur
     * @return liste des commentaires
     */
    @Override
    public List<Comment> getCommentsByAuthor(int idAuthor) {
        List<Comment> comments = new java.util.ArrayList<>();
        String sql = """
            SELECT c.*
            FROM comment c
            JOIN book b ON c.book_id = b.book_id
            JOIN book_author ba ON b.book_id = ba.book_id
            WHERE ba.author_id = ?
        """;
        try (var stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idAuthor);
            try (var rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Comment comment = DatabaseUtil.mapResultSetToEntity(rs, Comment.class);
                    comments.add(comment);
                }
            }
        } catch (Exception e) {
            System.err.println("Error retrieving comments by author: " + e.getMessage());
        }
        return comments;
    }

    /**
     * Retourne les commentaires associés à un éditeur.
     *
     * @param idPublisher id de l'éditeur
     * @return liste des commentaires
     */
    @Override
    public List<Comment> getCommentsByPublisher(int idPublisher) {
        List<Comment> comments = new java.util.ArrayList<>();
        String sql = """
            SELECT c.*
            FROM comment c
            JOIN book b ON c.book_id = b.book_id
            WHERE b.publisher_id = ?
        """;
        try (var stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPublisher);
            try (var rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Comment comment = DatabaseUtil.mapResultSetToEntity(rs, Comment.class);
                    comments.add(comment);
                }
            }
        } catch (Exception e) {
            System.err.println("Error retrieving comments by publisher: " + e.getMessage());
        }
        return comments;
    }
}
