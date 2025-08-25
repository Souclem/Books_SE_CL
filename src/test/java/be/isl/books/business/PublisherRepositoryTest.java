package be.isl.books.business;

import be.isl.books.business.psqlDb.PublisherRepository;
import be.isl.books.entity.Publisher;
import org.junit.jupiter.api.*;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PublisherRepositoryTest {

    Connection conn;
    IPublisherRepository repo;

    @BeforeEach
    void setup() throws Exception {
        conn = DatabaseTestConnection.getTestConnection();
        repo = new PublisherRepository(conn);
        DatabaseTestConnection.executeSqlScript(conn, "testData.sql");
    }

    @Test
    @Order(1)
    void testGetAll() throws Exception {
        List<Publisher> publishers = repo.getAll();
        assertEquals(3, publishers.size());
        assertTrue(publishers.stream().anyMatch(p -> p.getName().contains("Actif")));
    }

    @Test
    @Order(2)
    void testInsertValidPublisher() throws Exception {
        Publisher newPublisher = new Publisher();
        newPublisher.setName("Nouveau Editeur");
        repo.insert(newPublisher);

        List<Publisher> publishers = repo.getAll();
        assertEquals(4, publishers.size());
        assertTrue(publishers.stream().anyMatch(p -> p.getName().equals("Nouveau Editeur")));

        // Recherche avec plusieurs critères (sans id)
        Map<Field, String> criteria = new HashMap<>();
        Field nameField = Publisher.class.getDeclaredField("name");
        criteria.put(nameField, "Nouveau Editeur");
        List<Publisher> result = repo.searchByCriteria(criteria);
        assertEquals(1, result.size());
        assertEquals("Nouveau Editeur", result.get(0).getName());
    }

    @Test
    @Order(3)
    void testInsertNullNameFails() {
        Publisher publisher = new Publisher();
        publisher.setName(null); // NOT NULL

        assertThrows(Exception.class, () -> repo.insert(publisher));
    }

    @Test
    @Order(4)
    void testSearchByExactName() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field name = Publisher.class.getDeclaredField("name");
        criteria.put(name, "Éditeur Actif A");

        List<Publisher> result = repo.searchByCriteria(criteria);
        assertEquals(1, result.size());
        assertEquals("Éditeur Actif A", result.get(0).getName());
    }

    @Test
    @Order(5)
    void testSearchByNameContainsActif() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field name = Publisher.class.getDeclaredField("name");
        criteria.put(name, "%Actif%"); // LIKE

        List<Publisher> result = repo.searchByCriteria(criteria);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.getName().contains("Actif")));
    }

    @Test
    @Order(6)
    void testUpdateName() throws Exception {
        Field nameField = Publisher.class.getDeclaredField("name");
        repo.update(1, nameField, "Editeur Modifié");

        List<Publisher> publishers = repo.getAll();
        Publisher updated = publishers.stream().filter(p -> p.getId() == 1).findFirst().orElse(null);

        assertNotNull(updated);
        assertEquals("Editeur Modifié", updated.getName());
    }

    @Test
    @Order(7)
    void testDeletePublisher() throws Exception {
        repo.deletePublisher(2);
        List<Publisher> publishers = repo.getAll();
        assertEquals(2, publishers.size());
        assertTrue(publishers.stream().noneMatch(p -> p.getId() == 2));
    }
}
