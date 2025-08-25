package be.isl.books.entity;

import be.isl.books.util.ColumnDB;
import be.isl.books.util.TableDB;

import java.time.LocalDateTime;

/**
 * Entité représentant un commentaire sur un livre.
 */
@TableDB("comment")
public class Comment implements IEntity {

    @ColumnDB(value = "comment_id", nullable = false, insertable = false,primaryKey=true)
    private Integer id;

    @ColumnDB(value = "book_id", nullable = false)
    private Integer bookId;

    @ColumnDB(value = "comment")
    private String comment;

    @ColumnDB(value = "stars", nullable = false)
    private Integer stars;

    @ColumnDB(value = "hide",nullable = false)
    private Boolean hide;

    @ColumnDB(value = "inserted_ts", insertable = false)
    private LocalDateTime insertedTs;

    @ColumnDB(value = "updated_ts", insertable = false)
    private LocalDateTime updatedTs;

    /**
     * Constructeur par défaut (requis pour les tests et le mapping JDBC).
     */
    public Comment() {}

    /**
     * Constructeur complet pour les tests.
     */
    public Comment(Integer id, Integer bookId, String comment, Integer stars, Boolean hide, LocalDateTime insertedTs, LocalDateTime updatedTs) {
        this.id = id;
        this.bookId = bookId;
        this.comment = comment;
        this.stars = stars;
        this.hide = hide;
        this.insertedTs = insertedTs;
        this.updatedTs = updatedTs;
    }

    /** @return l'identifiant du commentaire */
    public Integer getId() { return id; }
    /** @param id identifiant du commentaire */
    public void setId(Integer id) { this.id = id; }

    /** @return l'identifiant du livre */
    public Integer getBookId() { return bookId; }
    /** @param bookId identifiant du livre */
    public void setBookId(Integer bookId) { this.bookId = bookId; }

    /** @return le texte du commentaire */
    public String getComment() { return comment; }
    /** @param comment texte du commentaire */
    public void setComment(String comment) { this.comment = comment; }

    /** @return nombre d'étoiles */
    public Integer getStars() { return stars; }
    /** @param stars nombre d'étoiles */
    public void setStars(Integer stars) { this.stars = stars; }

    /** @return si le commentaire est caché */
    public Boolean getHide() { return hide; }
    /** @param hide vrai si le commentaire est caché */
    public void setHide(Boolean hide) { this.hide = hide; }

    /** @return date d'insertion */
    public LocalDateTime getInsertedTs() { return insertedTs; }
    /** @param insertedTs date d'insertion */
    public void setInsertedTs(LocalDateTime insertedTs) { this.insertedTs = insertedTs; }

    /** @return date de mise à jour */
    public LocalDateTime getUpdatedTs() { return updatedTs; }
    /** @param updatedTs date de mise à jour */
    public void setUpdatedTs(LocalDateTime updatedTs) { this.updatedTs = updatedTs; }

    @Override
    public String toString() {
        return String.format(
            "|(id%-3s) |" +
            "  Book Id : %-3s |" +
            "  Stars : %-2s |" +
            "  Hide : %-5s |" +
            "  Comment : %-40s |\n",
            id,
            bookId,
            stars,
            hide,
            comment
        );
    }
}
