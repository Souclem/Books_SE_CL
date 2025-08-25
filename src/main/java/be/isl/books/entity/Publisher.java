package be.isl.books.entity;

import be.isl.books.util.ColumnDB;
import be.isl.books.util.TableDB;

import java.time.LocalDateTime;

/**
 * Entité représentant un éditeur.
 */
@TableDB("publisher")
public class Publisher implements IEntity {

    @ColumnDB(value = "publisher_id", nullable = false, insertable = false,primaryKey=true)
    private Integer id;

    @ColumnDB(value = "name", nullable = false, unique = true)
    private String name;

    @ColumnDB(value = "inserted_ts", insertable = false)
    private LocalDateTime insertedTs;

    @ColumnDB(value = "updated_ts", insertable = false)
    private LocalDateTime updatedTs;

    /**
     * Constructeur par défaut (requis pour les tests et le mapping JDBC).
     */
    public Publisher() {}

    /**
     * Constructeur complet pour les tests.
     */
    public Publisher(Integer id, String name, LocalDateTime insertedTs, LocalDateTime updatedTs) {
        this.id = id;
        this.name = name;
        this.insertedTs = insertedTs;
        this.updatedTs = updatedTs;
    }

    /** @return l'identifiant de l'éditeur */
    public Integer getId() { return id; }
    /** @param id identifiant de l'éditeur */
    public void setId(Integer id) { this.id = id; }

    /** @return le nom de l'éditeur */
    public String getName() { return name; }
    /** @param name nom de l'éditeur */
    public void setName(String name) { this.name = name; }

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
            "|(id%-3s) |  Name : %-30s |\n",
            id,
            name
        );
    }
}
