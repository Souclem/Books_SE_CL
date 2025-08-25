package be.isl.books.entity;

import be.isl.books.util.ColumnDB;
import be.isl.books.util.TableDB;

import java.time.LocalDateTime;

/**
 * Entité représentant la relation entre un livre et un auteur.
 */
@TableDB("book_author")
public class BookAuthor implements IEntity {

    @ColumnDB(value="book_id", nullable=false)
    private Integer bookId;

    @ColumnDB(value="author_id", nullable=false)
    private Integer authorId;

    @ColumnDB(value="inserted_ts", insertable=false)
    private LocalDateTime insertedTs;

    @ColumnDB(value="updated_ts", insertable=false)
    private LocalDateTime updatedTs;

    /**
     * Constructeur par défaut (requis pour les tests et le mapping JDBC).
     */
    public BookAuthor() {}

    /**
     * Constructeur complet pour les tests.
     */
    public BookAuthor(Integer bookId, Integer authorId, LocalDateTime insertedTs, LocalDateTime updatedTs) {
        this.bookId = bookId;
        this.authorId = authorId;
        this.insertedTs = insertedTs;
        this.updatedTs = updatedTs;
    }

    /** @return l'identifiant du livre */
    public Integer getBookId() { return bookId; }
    /** @param bookId identifiant du livre */
    public void setBookId(Integer bookId) { this.bookId = bookId; }

    /** @return l'identifiant de l'auteur */
    public Integer getAuthorId() { return authorId; }
    /** @param authorId identifiant de l'auteur */
    public void setAuthorId(Integer authorId) { this.authorId = authorId; }

    /** @return date d'insertion */
    public LocalDateTime getInsertedTs() { return insertedTs; }
    /** @param insertedTs date d'insertion */
    public void setInsertedTs(LocalDateTime insertedTs) { this.insertedTs = insertedTs; }

    /** @return date de mise à jour */
    public LocalDateTime getUpdatedTs() { return updatedTs; }
    /** @param updatedTs date de mise à jour */
    public void setUpdatedTs(LocalDateTime updatedTs) { this.updatedTs = updatedTs; }
}
