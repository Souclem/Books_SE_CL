package be.isl.books.business;

import be.isl.books.business.psqlDb.AuthorRepository;
import be.isl.books.entity.Author;
import org.junit.jupiter.api.*;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AuthorRepositoryTest {

    Connection conn;
    IAuthorRepository repo;

    @BeforeEach
    void setup() throws Exception {
        conn = DatabaseTestConnection.getTestConnection(); // vers books_test
        repo = new AuthorRepository(conn);
        DatabaseTestConnection.executeSqlScript(conn, "testData.sql");
    }

    @Test @Order(1)
    void getAll_retourne5_et_noms_attendus() throws Exception {
        List<Author> authors = repo.getAll();
        assertEquals(5, authors.size());
        Set<String> lastNames = authors.stream().map(Author::getLastName).collect(Collectors.toSet());
        assertTrue(lastNames.contains("Dupuis"));
        assertTrue(lastNames.contains("Martin"));
        assertTrue(lastNames.contains("Lemoine"));
        assertTrue(lastNames.contains("Isolé"));
    }

    @Test @Order(2)
    void insert_valide_via_nouveau_constructeur_et_search_multi_criteres() throws Exception {
        Author a = new Author(
                "George",
                "Orwell",
                "george.orwell@email.com",
                LocalDate.of(1903,6,25),
                LocalDateTime.now(),
                null
        );
        repo.insert(a);

        List<Author> all = repo.getAll();
        assertEquals(6, all.size());
        assertTrue(all.stream().anyMatch(x -> "Orwell".equals(x.getLastName())));

        Map<Field, String> crit = new HashMap<>();
        Field ln = Author.class.getDeclaredField("lastName");
        Field fn = Author.class.getDeclaredField("firstName");
        Field em = Author.class.getDeclaredField("email");
        Field bd = Author.class.getDeclaredField("birthDate");
        crit.put(ln, "Orwell");
        crit.put(fn, "George");
        crit.put(em, "george.orwell@email.com");
        crit.put(bd, "1903-06-25");

        List<Author> res = repo.searchByCriteria(crit);
        assertEquals(1, res.size());
        assertEquals("George", res.get(0).getFirstName());
    }

    @Test @Order(3)
    void insert_email_null_autorise() {
        Author a = new Author("Null","Email", null, LocalDate.of(1980,1,1), null, null);
        assertDoesNotThrow(() -> repo.insert(a));
    }

    @Test @Order(4)
    void insert_firstname_null_refuse() {
        Author a = new Author(null, "Fail", "fail@email.com", LocalDate.of(1980,1,1), null, null);
        assertThrows(Exception.class, () -> repo.insert(a));
    }

    @Test @Order(5)
    void search_exact_lastname_dupuis() throws Exception {
        Map<Field, String> c = new HashMap<>();
        c.put(Author.class.getDeclaredField("lastName"), "Dupuis");
        List<Author> res = repo.searchByCriteria(c);
        assertEquals(2, res.size());
        Set<String> firstNames = res.stream().map(Author::getFirstName).collect(Collectors.toSet());
        assertEquals(new HashSet<>(Arrays.asList("Alice","Clara")), firstNames);
    }

    @Test @Order(6)
    void search_birthdate_strictement_superieure_1970() throws Exception {
        Map<Field, String> c = new HashMap<>();
        c.put(Author.class.getDeclaredField("birthDate"), ">1976-01-01");
        List<Author> res = repo.searchByCriteria(c);
        assertTrue(res.stream().allMatch(a -> a.getBirthDate()!=null && a.getBirthDate().isAfter(LocalDate.of(1970,1,1))));
        // Dans la fixture : Alice (1980) uniquement (Clara = NULL).
        assertEquals(1, res.size());
        assertEquals("Alice", res.getFirst().getFirstName());
    }

    @Test @Order(7)
    void search_birthdate_strictement_inferieure_1980() throws Exception {
        Map<Field, String> c = new HashMap<>();
        c.put(Author.class.getDeclaredField("birthDate"), "<1980-01-01");
        List<Author> res = repo.searchByCriteria(c);
        assertTrue(res.stream().allMatch(a -> a.getBirthDate()!=null && a.getBirthDate().isBefore(LocalDate.of(1980,1,1))));
        assertEquals(1, res.size());
        assertEquals("Bob", res.getFirst().getFirstName());
    }

    @Test @Order(8)
    void update_email_sur_id1() throws Exception {
        Field email = Author.class.getDeclaredField("email");
        repo.update(1, email, "nouvel.email@email.com");
        List<Author> all = repo.getAll();
        Author a = all.stream().filter(x -> Objects.equals(x.getId(), 1)).findFirst().orElseThrow();
        assertEquals("nouvel.email@email.com", a.getEmail());
    }

    @Test @Order(9)
    void delete_auteur_cascade_book_author() throws Exception {
        int beforeBA;
        try (PreparedStatement ps = conn.prepareStatement("select count(*) from book_author");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            beforeBA = rs.getInt(1);
        }

        repo.deleteAuthor(2); // Bob

        List<Author> authors = repo.getAll();
        assertEquals(4, authors.size());
        assertTrue(authors.stream().noneMatch(a -> a.getId() == 2));

        int afterBA;
        try (PreparedStatement ps = conn.prepareStatement("select count(*) from book_author");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            afterBA = rs.getInt(1);
        }
        assertTrue(afterBA < beforeBA, "ON DELETE CASCADE attendu sur book_author");
    }

    @Test @Order(10)
    void search_like_email_com() throws Exception {
        Map<Field, String> c = new HashMap<>();
        c.put(Author.class.getDeclaredField("email"), "%email.com%");
        List<Author> res = repo.searchByCriteria(c);
        Set<String> firstNames = res.stream().map(Author::getFirstName).collect(Collectors.toSet());
        assertEquals(new HashSet<>(Arrays.asList("Alice","Clara")), firstNames);
    }

    @Test @Order(11)
    void insert_email_duplique_refuse() throws Exception {
        Author dup = new Author("Alicia", "Dup", "alice@email.com", LocalDate.of(1990,1,1), null, null);
        assertThrows(Exception.class, () -> repo.insert(dup), "UNIQUE(email) doit être respecté");
    }

    @Test @Order(12)
    void insert_email_trop_long_refuse() {
        String longMail = "a".repeat(151);
        Author a = new Author("Long","Email", longMail, LocalDate.of(1999,1,1), null, null);
        assertThrows(Exception.class, () -> repo.insert(a), "VARCHAR(150) dépassement");
    }

    @Test @Order(13)
    void update_firstname_null_refuse() throws Exception {
        Field firstName = Author.class.getDeclaredField("firstName");
        assertThrows(Exception.class, () -> repo.update(1, firstName, null));
    }

    @Test @Order(14)
    void update_email_devient_null_ok() throws Exception {
        Field email = Author.class.getDeclaredField("email");
        repo.update(1, email, null);
        Author a = repo.getAll().stream().filter(x -> Objects.equals(x.getId(),1)).findFirst().orElseThrow();
        assertNull(a.getEmail());
    }

    @Test @Order(15)
    void update_sur_id_inexistant_ne_change_pas_nb_lignes() throws Exception {
        int before = repo.getAll().size();
        Field lastName = Author.class.getDeclaredField("lastName");
        try { repo.update(9999, lastName, "Ghost"); } catch (Exception ignored) {}
        int after = repo.getAll().size();
        assertEquals(before, after);
    }

    @Test @Order(16)
    void search_multi_criteres_AND() throws Exception {
        Map<Field, String> c = new HashMap<>();
        c.put(Author.class.getDeclaredField("lastName"), "Dupuis");
        c.put(Author.class.getDeclaredField("email"), "%email.com%");
        List<Author> res = repo.searchByCriteria(c);
        Set<String> firstNames = res.stream().map(Author::getFirstName).collect(Collectors.toSet());
        assertEquals(new HashSet<>(Arrays.asList("Alice","Clara")), firstNames);
    }

    @Test @Order(17)
    void search_pas_d_injection_sql() throws Exception {
        Map<Field, String> c = new HashMap<>();
        c.put(Author.class.getDeclaredField("lastName"), "Dupuis' OR '1'='1");
        List<Author> res = repo.searchByCriteria(c);
        assertTrue(res.size() <= 2, "Doit utiliser des requêtes paramétrées");
    }

    @Test @Order(18)
    void delete_id_inexistant_ok() {
        assertDoesNotThrow(() -> repo.deleteAuthor(9999));
    }

    @Test @Order(19)
    void insert_trim_eventuel_non_bloquant() throws Exception {
        Author a = new Author("  Victor  ", "  Hugo  ", "  hugo@email.com  ", LocalDate.of(1802,2,26), null, null);
        repo.insert(a);
        Map<Field, String> c = new HashMap<>();
        c.put(Author.class.getDeclaredField("email"), "%hugo@email.com%");
        List<Author> res = repo.searchByCriteria(c);
        assertFalse(res.isEmpty());
    }

    @Test @Order(20)
    void insert_genere_un_id() throws Exception {
        Author a = new Author("Gen","Id", null, null, null, null);
        repo.insert(a);
        List<Author> all = repo.getAll();
        Optional<Author> found = all.stream().filter(x -> "Gen".equals(x.getFirstName()) && "Id".equals(x.getLastName())).findFirst();
        assertTrue(found.isPresent());
        assertNotNull(found.get().getId());
    }
}
