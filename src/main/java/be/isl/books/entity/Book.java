// Book.java
package be.isl.books.entity;

import be.isl.books.util.ColumnDB;
import be.isl.books.util.TableDB;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entité représentant un livre.
 */
@TableDB("book")
public class Book implements IEntity {

    @ColumnDB(value = "book_id", nullable = false, insertable = false,primaryKey=true)
    private Integer id;

    @ColumnDB(value = "title", nullable = false)
    private String title;

    @ColumnDB(value = "description")
    private String description;

    @ColumnDB(value = "nb_pages")
    private Integer nbPages;

    @ColumnDB(value = "isbn", unique = true)
    private String isbn;

    @ColumnDB(value = "price")
    private Float price;

    @ColumnDB(value = "publication_date")
    private LocalDate publicationDate;

    @ColumnDB(value = "publisher_id")
    private Integer publisherId;

    @ColumnDB(value = "inserted_ts", insertable = false)
    private LocalDateTime insertedTs;

    @ColumnDB(value = "updated_ts", insertable = false)
    private LocalDateTime updatedTs;

    /**
     * Constructeur par défaut (requis pour les tests et le mapping JDBC).
     */
    public Book() {}

    /**
     * Constructeur complet pour les tests.
     */
    public Book(Integer id, String title, String description, Integer nbPages, String isbn, Float price,
                LocalDate publicationDate, Integer publisherId, LocalDateTime insertedTs, LocalDateTime updatedTs) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.nbPages = nbPages;
        this.isbn = isbn;
        this.price = price;
        this.publicationDate = publicationDate;
        this.publisherId = publisherId;
        this.insertedTs = insertedTs;
        this.updatedTs = updatedTs;
    }

    /** @return l'identifiant du livre */
    public Integer getId() { return id; }
    /** @param id identifiant du livre */
    public void setId(Integer id) { this.id = id; }

    /** @return le titre du livre */
    public String getTitle() { return title; }
    /** @param title titre du livre */
    public void setTitle(String title) { this.title = title; }

    /** @return la description du livre */
    public String getDescription() { return description; }
    /** @param description description du livre */
    public void setDescription(String description) { this.description = description; }

    /** @return le nombre de pages */
    public Integer getNbPages() { return nbPages; }
    /** @param nbPages nombre de pages */
    public void setNbPages(Integer nbPages) { this.nbPages = nbPages; }

    /** @return l'ISBN */
    public String getIsbn() { return isbn; }
    /** @param isbn ISBN du livre */
    public void setIsbn(String isbn) { this.isbn = isbn; }

    /** @return le prix */
    public Float getPrice() { return price; }
    /** @param price prix du livre */
    public void setPrice(Float price) { this.price = price; }

    /** @return la date de publication */
    public LocalDate getPublicationDate() { return publicationDate; }
    /** @param publicationDate date de publication */
    public void setPublicationDate(LocalDate publicationDate) { this.publicationDate = publicationDate; }

    /** @return l'identifiant de l'éditeur */
    public Integer getPublisherId() { return publisherId; }
    /** @param publisherId identifiant de l'éditeur */
    public void setPublisherId(Integer publisherId) { this.publisherId = publisherId; }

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
            "  Title : %-20s |" +
            "  ISBN : %-15s |" +
            "  Price : %-8.2f |" +
            "  Nb Pages : %-5s |" +
            "  Publication Date : %-10s |\n",
            id,
            title,
            isbn,
            price != null ? price : 0.0f,
            nbPages != null ? nbPages : "",
            publicationDate
        );
    }
}
