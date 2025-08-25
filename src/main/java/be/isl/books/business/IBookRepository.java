/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package be.isl.books.business;

import be.isl.books.entity.Book;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Interface du repository pour la gestion des livres.
 * Permet d'effectuer les opérations CRUD et de recherche sur les livres.
 * @author lonne
 */
public interface IBookRepository {

    /**
     * Recherche des livres selon des critères.
     * @param pkField map de critères (champ, valeur)
     * @return liste des livres correspondants
     */
    List<Book> searchByCriteria(Map<Field, String> pkField);

    /**
     * Retourne tous les livres.
     * @return liste des livres
     * @throws SQLException en cas d'erreur SQL
     */
    List<Book> getAllBooks() throws SQLException;

    /**
     * Insère un livre en base.
     * @param book le livre à insérer
     */
    void insert(Book book);

    /**
     * Met à jour un champ d'un livre.
     * @param bookId id du livre
     * @param key champ à modifier
     * @param value nouvelle valeur
     */
    void update(int bookId, Field key, Object value);

    /**
     * Supprime un livre par son id.
     * @param bookId id du livre à supprimer
     */
    void deleteBook(int bookId);

    /**
     * Recherche des livres par nom et date de naissance de l'auteur.
     * @param firstName prénom de l'auteur
     * @param lastName nom de l'auteur
     * @param birthDateStr date de naissance de l'auteur (yyyy-MM-dd)
     * @return liste des livres correspondants
     */
    List<Book> searchBooksByAuthorNameAndBirthDate(String firstName, String lastName, String birthDateStr);

}
