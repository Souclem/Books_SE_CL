/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package be.isl.books.business.psqlDb;

import be.isl.books.business.IPublisherRepository;
import be.isl.books.entity.Publisher;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Repository pour la gestion des éditeurs en base de données.
 *
 * @author lonne
 */
public class PublisherRepository implements IPublisherRepository {

    private final Connection conn;

    /**
     * Constructeur du repository éditeur.
     *
     * @param conn connexion JDBC
     */
    public PublisherRepository(Connection conn) {
        this.conn = conn;
    }

    /**
     * Retourne tous les éditeurs.
     *
     * @return liste des éditeurs
     */
    @Override
    public List<Publisher> getAll() {
        try {
            return DatabaseUtil.getAll(conn, Publisher.class);
        } catch (SQLException e) {
            System.err.println("Error retrieving publishers: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Recherche des éditeurs selon des critères.
     *
     * @param criteria map de critères (champ, valeur)
     * @return liste des éditeurs correspondants
     */
    @Override
    public List<Publisher> searchByCriteria(Map<Field, String> criteria) {
        return DatabaseUtil.searchByCriteria(conn, Publisher.class, criteria);
    }

    /**
     * Insère un éditeur en base.
     *
     * @param publisher l'éditeur à insérer
     */
    @Override
    public void insert(Publisher publisher) {
        try {
            DatabaseUtil.insert(conn, publisher);
        } catch (SQLException e) {
            System.err.println("Error inserting publisher: " + e.getMessage());
        }
    }

    /**
     * Met à jour un champ d'un éditeur.
     *
     * @param publisherId id de l'éditeur
     * @param key champ à modifier
     * @param value nouvelle valeur
     */
    @Override
    public void update(int publisherId, Field key, Object value) {
        try {
            DatabaseUtil.update(conn, publisherId, key, value);
        } catch (SQLException e) {
            System.err.println("Error updating publisher: " + e.getMessage());
        }
    }

    /**
     * Supprime un éditeur par son id.
     *
     * @param publisherId id de l'éditeur à supprimer
     */
    @Override
    public void deletePublisher(int publisherId) {
        try {
            DatabaseUtil.delete(conn, Publisher.class, publisherId);
        } catch (SQLException e) {
            System.err.println("Error deleting publisher: " + e.getMessage());
        }
    }
    // Other methods for publisher management can be added here
}
