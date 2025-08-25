// Author.java
package be.isl.books.entity;

import be.isl.books.util.ColumnDB;
import be.isl.books.util.TableDB;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entité représentant un auteur.
 */
@TableDB("author")
public class Author implements IEntity {

    @ColumnDB(value="author_id", nullable=false, insertable=false, primaryKey=true)
    private Integer id;

    @ColumnDB(value="first_name", nullable=false)
    private String firstName;

    @ColumnDB(value="last_name", nullable=false)
    private String lastName;

    @ColumnDB(value="email")
    private String email;

    @ColumnDB(value="date_of_birth")
    private LocalDate birthDate;

    @ColumnDB(value="inserted_ts", insertable=false)
    private LocalDateTime insertedTs;

    @ColumnDB(value="updated_ts", insertable=false)
    private LocalDateTime updatedTs;

    /**
     * Constructeur complet pour les tests.
     */
    public Author(String firstName,
                  String lastName,
                  String email,
                  LocalDate birthDate,
                  LocalDateTime insertedTs,
                  LocalDateTime updatedTs) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.birthDate = birthDate;
        this.insertedTs = insertedTs;
        this.updatedTs = updatedTs;
    }

    /**
     * Constructeur par défaut (requis pour les tests et le mapping JDBC).
     */
    public Author() {}

    /** @return l'identifiant de l'auteur */
    public Integer getId() { return id; }
    /** @param id identifiant de l'auteur */
    public void setId(Integer id) { this.id = id; }

    /** @return le prénom de l'auteur */
    public String getFirstName() { return firstName; }
    /** @param firstName prénom de l'auteur */
    public void setFirstName(String firstName) { this.firstName = firstName; }

    /** @return le nom de l'auteur */
    public String getLastName() { return lastName; }
    /** @param lastName nom de l'auteur */
    public void setLastName(String lastName) { this.lastName = lastName; }

    /** @return l'email de l'auteur */
    public String getEmail() { return email; }
    /** @param email email de l'auteur */
    public void setEmail(String email) { this.email = email; }

    /** @return la date de naissance */
    public LocalDate getBirthDate() { return birthDate; }
    /** @param birthDate date de naissance */
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    /** @return date d'insertion */
    public LocalDateTime getInsertedTs() { return insertedTs; }
    /** @param insertedTs date d'insertion */
    public void setInsertedTs(LocalDateTime insertedTs) { this.insertedTs = insertedTs; }

    /** @return date de mise à jour */
    public LocalDateTime getUpdatedTs() { return updatedTs; }
    /** @param updatedTs date de mise à jour */
    public void setUpdatedTs(LocalDateTime updatedTs) { this.updatedTs = updatedTs; }

    /**
     * Affichage lisible de l'auteur.
     */
    @Override
    public String toString() {
        return String.format(
            "|(id%-3s) |" +
            "  First Name : %-15s |" +
            "  Last Name : %-15s |" +
            "  Email : %-30s |" +
            "  Birth Date : %-10s |\n",
            id,
            firstName,
            lastName,
            email,
            birthDate
        );
    }
}
