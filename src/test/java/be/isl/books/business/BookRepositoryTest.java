package be.isl.books.business;

import be.isl.books.business.psqlDb.BookRepository;
import be.isl.books.entity.Book;
import org.junit.jupiter.api.*;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BookRepositoryTest {

    Connection conn;
    IBookRepository repo;

    @BeforeEach
    void setup() throws Exception {
        conn = DatabaseTestConnection.getTestConnection();
        repo = new BookRepository(conn);
        DatabaseTestConnection.executeSqlScript(conn, "testData.sql");
    }

    @Test
    @Order(1)
    void testGetAllBooks() throws Exception {
        List<Book> books = repo.getAllBooks();
        assertEquals(5, books.size()); // testData.sql contient 5 livres
        assertTrue(books.stream().anyMatch(b -> b.getTitle().contains("auteur")));
        assertTrue(books.stream().anyMatch(b -> b.getTitle().contains("commentaire")));
    }

    @Test
    @Order(2)
    void testInsertValidBook() throws Exception {
        Book newBook = new Book();
        newBook.setTitle("1984");
        newBook.setDescription("Roman dystopique");
        newBook.setNbPages(350);
        newBook.setIsbn("9780000001984");
        newBook.setPrice(11.50f);
        newBook.setPublicationDate(LocalDate.of(1949, 6, 8));
        newBook.setPublisherId(1);
        repo.insert(newBook);

        List<Book> books = repo.getAllBooks();
        assertEquals(6, books.size());
        assertTrue(books.stream().anyMatch(b -> b.getTitle().equals("1984")));

        // Recherche avec plusieurs critères (sans id)
        Map<Field, String> criteria = new HashMap<>();
        Field titleField = Book.class.getDeclaredField("title");
        Field descriptionField = Book.class.getDeclaredField("description");
        Field nbPagesField = Book.class.getDeclaredField("nbPages");
        Field isbnField = Book.class.getDeclaredField("isbn");
        Field priceField = Book.class.getDeclaredField("price");
        Field publicationDateField = Book.class.getDeclaredField("publicationDate");
        Field publisherIdField = Book.class.getDeclaredField("publisherId");
        criteria.put(titleField, "1984");
        criteria.put(descriptionField, "Roman dystopique");
        criteria.put(nbPagesField, "350");
        criteria.put(isbnField, "9780000001984");
        criteria.put(priceField, "11.5");
        criteria.put(publicationDateField, "1949-06-08");
        criteria.put(publisherIdField, "1");
        List<Book> result = repo.searchByCriteria(criteria);
        assertEquals(1, result.size());
        assertEquals("1984", result.getFirst().getTitle());
    }

    @Test
    @Order(3)
    void testInsertNullTitleFails() {
        Book book = new Book();
        book.setTitle(null); // NOT NULL
        book.setIsbn("9780000000000");
        book.setPrice(10.0f);
        book.setPublisherId(1);

        assertThrows(Exception.class, () -> repo.insert(book));
    }

    @Test
    @Order(4)
    void testSearchByExactTitle() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field title = Book.class.getDeclaredField("title");
        criteria.put(title, "Livre avec un auteur et un commentaire");

        List<Book> result = repo.searchByCriteria(criteria);
        assertEquals(1, result.size());
        assertEquals("Livre avec un auteur et un commentaire", result.get(0).getTitle());
    }

    @Test
    @Order(5)
    void testSearchByNbPagesGreaterThan() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field nbPages = Book.class.getDeclaredField("nbPages");
        criteria.put(nbPages, ">150");

        List<Book> result = repo.searchByCriteria(criteria);
        assertTrue(result.stream().allMatch(b -> b.getNbPages() != null && b.getNbPages() > 150));
        assertEquals(2, result.size()); // Livres avec nb_pages > 150
    }

    @Test
    @Order(6)
    void testSearchByPriceLessThan() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field price = Book.class.getDeclaredField("price");
        criteria.put(price, "<10.0");

        List<Book> result = repo.searchByCriteria(criteria);
        assertTrue(result.stream().allMatch(b -> b.getPrice() != null && b.getPrice() < 10.0f));
        assertEquals(2, result.size()); // Livres avec prix < 10.0
    }

    @Test
    @Order(7)
    void testUpdateTitle() throws Exception {
        Field titleField = Book.class.getDeclaredField("title");
        repo.update(1, titleField, "Nouveau titre");

        List<Book> books = repo.getAllBooks();
        Book updated = books.stream().filter(b -> b.getId() == 1).findFirst().orElse(null);

        assertNotNull(updated);
        assertEquals("Nouveau titre", updated.getTitle());
    }

    @Test
    @Order(8)
    void testDeleteBook() throws Exception {
        repo.deleteBook(2);
        List<Book> books = repo.getAllBooks();
        assertEquals(4, books.size());
        assertTrue(books.stream().noneMatch(b -> b.getId() == 2));
    }

    @Test
    @Order(9)
    void testSearchByPublisherId() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field publisherId = Book.class.getDeclaredField("publisherId");
        criteria.put(publisherId, "1");

        List<Book> result = repo.searchByCriteria(criteria);
        assertEquals(3, result.size()); // 3 livres chez publisher_id=1
        assertTrue(result.stream().allMatch(b -> b.getPublisherId() == 1));
    }

    @Test
    @Order(10)
    void testSearchByTitleContainsAuteur() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field title = Book.class.getDeclaredField("title");
        criteria.put(title, "%auteur%"); // LIKE

        List<Book> result = repo.searchByCriteria(criteria);
        assertEquals(4, result.size()); // 2 titres contenant "auteur"
        assertTrue(result.stream().allMatch(b -> b.getTitle().contains("auteur")));
    }
}
