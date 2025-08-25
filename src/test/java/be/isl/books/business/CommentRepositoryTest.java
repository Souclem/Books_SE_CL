package be.isl.books.business;

import be.isl.books.business.psqlDb.CommentRepository;
import be.isl.books.entity.Comment;
import org.junit.jupiter.api.*;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CommentRepositoryTest {

    Connection conn;
    ICommentRepository repo;

    @BeforeEach
    void setup() throws Exception {
        conn = DatabaseTestConnection.getTestConnection();
        repo = new CommentRepository(conn);
        DatabaseTestConnection.executeSqlScript(conn, "testData.sql");
    }

    @Test
    @Order(1)
    void testGetAllComments() throws Exception {
        List<Comment> comments = repo.getAll();
        assertEquals(6, comments.size()); // testData.sql contient maintenant 6 commentaires
        assertTrue(comments.stream().anyMatch(c -> c.getComment() != null && c.getComment().contains("lecture")));
        assertTrue(comments.stream().anyMatch(c -> c.getStars() != null && c.getStars() == 5));
    }

    @Test
    @Order(2)
    void testGetCommentsByAuthor() throws Exception {
        // Alice Dupuis (author_id=1) a écrit le livre book_id=1,2et,3, qui possèdent 5 commentaires sur les 6
        List<Comment> comments = repo.getCommentsByAuthor(1);
        assertEquals(5, comments.size());
        assertTrue(comments.stream().anyMatch(c -> c.getBookId() == 1));
    }

    @Test
    @Order(3)
    void testGetCommentsByPublisher() throws Exception {
        // publisher_id=1 a les livres book_id=1, book_id=2 et book_id=5
        List<Comment> comments = repo.getCommentsByPublisher(1);
        assertTrue(comments.stream().anyMatch(c -> c.getBookId() == 1 || c.getBookId() == 2 || c.getBookId() == 5));
    }

    @Test
    @Order(4)
    void testInsertValidComment() throws Exception {
        Comment newComment = new Comment();
        newComment.setBookId(1);
        newComment.setComment("Nouveau commentaire");
        newComment.setStars(4);
        newComment.setHide(false);
        newComment.setInsertedTs(LocalDateTime.now());
        repo.insert(newComment);

        List<Comment> comments = repo.getAll();
        assertEquals(7, comments.size());
        assertTrue(comments.stream().anyMatch(c -> "Nouveau commentaire".equals(c.getComment())));

        // Recherche multi-critères
        Map<Field, String> criteria = new HashMap<>();
        Field bookIdField = Comment.class.getDeclaredField("bookId");
        Field commentField = Comment.class.getDeclaredField("comment");
        Field starsField = Comment.class.getDeclaredField("stars");
        Field hideField = Comment.class.getDeclaredField("hide");
        criteria.put(bookIdField, "1");
        criteria.put(commentField, "Nouveau commentaire");
        criteria.put(starsField, "4");
        criteria.put(hideField, Boolean.FALSE.toString());
        List<Comment> result = repo.searchByCriteria(criteria);
        assertEquals(1, result.size());
        assertEquals("Nouveau commentaire", result.get(0).getComment());
    }

    @Test
    @Order(5)
    void testInsertNullCommentAllowed() throws Exception {
        Comment comment = new Comment();
        comment.setBookId(1);
        comment.setComment(null);
        comment.setStars(3);
        comment.setHide(false);

        assertDoesNotThrow(() -> repo.insert(comment));
    }

    @Test
    @Order(6)
    void testInsertNullBookIdFails() {
        Comment comment = new Comment();
        comment.setBookId(null); // NOT NULL
        comment.setComment("Fail");
        comment.setStars(2);
        comment.setHide(false);

        assertThrows(Exception.class, () -> repo.insert(comment));
    }

    @Test
    @Order(7)
    void testSearchByExactComment() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field commentField = Comment.class.getDeclaredField("comment");
        criteria.put(commentField, "Super lecture !");

        List<Comment> result = repo.searchByCriteria(criteria);
        assertEquals(1, result.size());
        assertEquals("Super lecture !", result.get(0).getComment());
    }

    @Test
    @Order(8)
    void testSearchByStarsGreaterThan() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field starsField = Comment.class.getDeclaredField("stars");
        criteria.put(starsField, ">3");

        List<Comment> result = repo.searchByCriteria(criteria);
        assertTrue(result.stream().allMatch(c -> c.getStars() != null && c.getStars() > 3));
    }

    @Test
    @Order(9)
    void testSearchByHideFalse() throws Exception {
        Map<Field, String> criteria = new HashMap<>();
        Field hideField = Comment.class.getDeclaredField("hide");
        criteria.put(hideField, "false");

        List<Comment> result = repo.searchByCriteria(criteria);
        assertTrue(result.stream().allMatch(c -> Boolean.FALSE.equals(c.getHide())));
    }

    @Test
    @Order(10)
    void testUpdateCommentText() throws Exception {
        Field commentField = Comment.class.getDeclaredField("comment");
        repo.update(1, commentField, "Commentaire modifié");

        List<Comment> comments = repo.getAll();
        Comment updated = comments.stream().filter(c -> c.getId() == 1).findFirst().orElse(null);

        assertNotNull(updated);
        assertEquals("Commentaire modifié", updated.getComment());
    }

    @Test
    @Order(11)
    void testDeleteComment() throws Exception {
        repo.deleteComment(2);
        List<Comment> comments = repo.getAll();
        assertEquals(5, comments.size());
        assertTrue(comments.stream().noneMatch(c -> c.getId() == 2));
    }
}
