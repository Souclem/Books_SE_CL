package be.isl.books.business;

import be.isl.books.business.psqlDb.BookAuthorRepository;
import be.isl.books.entity.Author;
import be.isl.books.entity.Book;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BookAuthorRepositoryTest {

    Connection conn;
    IBookAuthorRepository repo;

    @BeforeEach
    void setup() throws Exception {
        conn = DatabaseTestConnection.getTestConnection();
        repo = new BookAuthorRepository(conn);
        DatabaseTestConnection.executeSqlScript(conn, "testData.sql");
    }

    @Test
    @Order(1)
    void testListBooksByAuthor() throws Exception {
        // Alice Dupuis (author_id=1) a écrit les livres book_id=1,2,3
        Map<Book, List<Author>> booksAuthors = repo.listBooksByAuthor(1);
        assertFalse(booksAuthors.isEmpty());
        assertTrue(booksAuthors.keySet().stream().anyMatch(b -> b.getId() == 1));
        assertTrue(booksAuthors.values().stream().flatMap(List::stream).anyMatch(a -> a.getId() == 1));
    }

    @Test
    @Order(2)
    void testAddAuthorToBookAndIsAuthorInBook() throws Exception {
        repo.addAuthorToBook(2, 3); // Ajoute author_id=3 au livre book_id=2
        assertTrue(repo.isAuthorInBook(2, 3));
    }

    @Test
    @Order(3)
    void testDeleteAuthorFromBook() throws Exception {
        repo.addAuthorToBook(2, 3);
        assertTrue(repo.isAuthorInBook(2, 3));
        repo.deleteAuthorFromBook(2, 3);
        assertFalse(repo.isAuthorInBook(2, 3));
    }

    @Test
    @Order(4)
    void testGetAuthorsByBookId() throws Exception {
        // book_id=1 a au moins un auteur
        List<Author> authors = repo.getAuthorsByBookId(1);
        assertFalse(authors.isEmpty());
        assertTrue(authors.stream().anyMatch(a -> a.getId() == 1));
    }

    @Test
    @Order(5)
    void testAddAuthorToBookWithNonExistingIds() {
        // Supposons que l'id 9999 n'existe pas
        assertThrows(IllegalArgumentException.class, () -> repo.addAuthorToBook(9999, 9999));
        // Après tentative, l'auteur ne doit pas être dans le livre
        assertFalse(repo.isAuthorInBook(9999, 9999));
    }

    @Test
    @Order(6)
    void testDeleteAuthorFromBookWithNonExistingIds() {
        // Supposons que l'id 8888 n'existe pas
        assertDoesNotThrow(() -> repo.deleteAuthorFromBook(8888, 8888));
        // Rien ne doit se passer, pas d'exception
        assertFalse(repo.isAuthorInBook(8888, 8888));
    }
}
