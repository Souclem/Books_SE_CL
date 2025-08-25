/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package be.isl.books.business;

import be.isl.books.entity.Author;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Interface du repository pour la gestion des auteurs.
 * Permet d'effectuer les opérations CRUD et de recherche sur les auteurs.
 * @author lonne
 */
public interface IAuthorRepository {

    /**
     * Insère un auteur en base.
     * @param author l'auteur à insérer
     * @throws SQLException en cas d'erreur SQL
     */
    void insert(Author author) throws SQLException;

    /**
     * Retourne tous les auteurs.
     * @return liste des auteurs
     * @throws SQLException en cas d'erreur SQL
     */
    List<Author> getAll() throws SQLException;

    /**
     * Recherche des auteurs selon des critères.
     * @param criteria map de critères (champ, valeur)
     * @return liste des auteurs correspondants
     */
    List<Author> searchByCriteria(Map<Field, String> criteria);

    /**
     * Met à jour un champ d'un auteur.
     * @param authorId id de l'auteur
     * @param key champ à modifier
     * @param value nouvelle valeur
     * @throws SQLException en cas d'erreur SQL
     */
    void update(int authorId, Field key, Object value) throws SQLException;

    /**
     * Supprime un auteur par son id.
     * @param idAuthor id de l'auteur à supprimer
     * @throws SQLException en cas d'erreur SQL
     */
    void deleteAuthor(int idAuthor) throws SQLException;
}
