package be.isl.books.business.psqlDb;

import be.isl.books.business.IBookAuthorRepository;
import be.isl.books.entity.Author;
import be.isl.books.entity.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/**
 * Repository pour la gestion des relations livre-auteur en base de données.
 * @author lonne
 */
public class BookAuthorRepository implements IBookAuthorRepository {

    private final Connection connection;

    /**
     * Constructeur du repository livre-auteur.
     * @param connection connexion JDBC
     */
    public BookAuthorRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Liste les livres associés à un auteur.
     * @param authorId id de l'auteur
     * @return map livre -> liste d'auteurs
     */
    @Override
    public Map<Book, List<Author>> listBooksByAuthor(int authorId) {
        Map<Book, List<Author>> result = new LinkedHashMap<>();
        String query = "SELECT b.book_id AS book_id, b.title AS book_title, " +
                       "a.author_id AS author_id, a.last_name, a.first_name " +
                       "FROM book b " +
                       "JOIN book_author ba ON b.book_id = ba.book_id " +
                       "JOIN author a ON ba.author_id = a.author_id " +
                       "WHERE b.book_id IN (SELECT book_id FROM book_author WHERE author_id = ?) " +
                       "ORDER BY b.book_id, a.author_id";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, authorId);
            try (ResultSet rs = stmt.executeQuery()) {
                Map<Integer, Book> bookMap = new HashMap<>();
                while (rs.next()) {
                    int bookId = rs.getInt("book_id");
                    Book book = bookMap.computeIfAbsent(bookId, id -> {
                        Book b = new Book();
                        b.setId(bookId);
                        try {
                            b.setTitle(rs.getString("book_title"));
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                        result.put(b, new ArrayList<>());
                        return b;
                    });
                    Author author = new Author();
                    author.setId(rs.getInt("author_id"));
                    author.setLastName(rs.getString("last_name"));
                    author.setFirstName(rs.getString("first_name"));
                    result.get(book).add(author);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des livres et auteurs", e);
        }
        return result;
    }

    /**
     * Ajoute un auteur à un livre.
     * @param bookId id du livre
     * @param authorId id de l'auteur
     */
    @Override
    public void addAuthorToBook(int bookId, int authorId) {
        boolean bookExists = false;
        boolean authorExists = false;
        try (PreparedStatement stmtBook = connection.prepareStatement("SELECT 1 FROM book WHERE book_id = ?")) {
            stmtBook.setInt(1, bookId);
            try (ResultSet rs = stmtBook.executeQuery()) {
                bookExists = rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification du livre : " + e.getMessage());
            return;
        }
        try (PreparedStatement stmtAuthor = connection.prepareStatement("SELECT 1 FROM author WHERE author_id = ?")) {
            stmtAuthor.setInt(1, authorId);
            try (ResultSet rs = stmtAuthor.executeQuery()) {
                authorExists = rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification de l'auteur : " + e.getMessage());
            return;
        }
        if (!bookExists || !authorExists) {
            System.err.println("Le livre ou l'auteur n'existe pas. Veuillez vérifier les IDs.");
            throw new IllegalArgumentException("Le livre ou l'auteur n'existe pas. Veuillez vérifier les IDs.");
        }

        String sql = "INSERT INTO book_author (book_id, author_id) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            stmt.setInt(2, authorId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de l'auteur au livre : " + e.getMessage());
        }
    }

    /**
     * Vérifie si un auteur est associé à un livre.
     * @param bookId id du livre
     * @param authorId id de l'auteur
     * @return true si l'auteur est dans le livre, false sinon
     */
    @Override
    public boolean isAuthorInBook(int bookId, int authorId) {
        String sql = "SELECT COUNT(*) FROM book_author WHERE book_id = ? AND author_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            stmt.setInt(2, authorId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la vérification de l'auteur dans le livre", e);
        }
        return false;
    }

    /**
     * Supprime l'association entre un auteur et un livre.
     * @param idBook id du livre
     * @param idAuthor id de l'auteur
     */
    @Override
    public void deleteAuthorFromBook(int idBook, int idAuthor) {
        String sql = "DELETE FROM book_author WHERE book_id = ? AND author_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idBook);
            stmt.setInt(2, idAuthor);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de l'auteur du livre", e);
        }
    }

    /**
     * Retourne la liste des auteurs d'un livre.
     * @param bookId id du livre
     * @return liste des auteurs
     */
    @Override
    public List<Author> getAuthorsByBookId(int bookId) {
        List<Author> authors = new ArrayList<>();
        String query = "SELECT a.author_id, a.first_name, a.last_name " +
                       "FROM author a " +
                       "JOIN book_author ba ON a.author_id = ba.author_id " +
                       "WHERE ba.book_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Author author = new Author();
                    author.setId(rs.getInt("author_id"));
                    author.setFirstName(rs.getString("first_name"));
                    author.setLastName(rs.getString("last_name"));
                    authors.add(author);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des auteurs du livre", e);
        }
        return authors;
    }
}
