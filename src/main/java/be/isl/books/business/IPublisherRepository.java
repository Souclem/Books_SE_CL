/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package be.isl.books.business;

import be.isl.books.entity.Publisher;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * Interface du repository pour la gestion des éditeurs.
 * Permet d'effectuer les opérations CRUD et de recherche sur les éditeurs.
 * @author lonne
 */
public interface IPublisherRepository {

    /**
     * Retourne tous les éditeurs.
     * @return liste des éditeurs
     */
    List<Publisher> getAll();

    /**
     * Recherche des éditeurs selon des critères.
     * @param criteria map de critères (champ, valeur)
     * @return liste des éditeurs correspondants
     */
    List<Publisher> searchByCriteria(Map<Field, String> criteria);

    /**
     * Insère un éditeur en base.
     * @param publisher l'éditeur à insérer
     */
    void insert(Publisher publisher);

    /**
     * Met à jour un champ d'un éditeur.
     * @param publisherId id de l'éditeur
     * @param key champ à modifier
     * @param value nouvelle valeur
     */
    void update(int publisherId, Field key, Object value);

    /**
     * Supprime un éditeur par son id.
     * @param publisherId id de l'éditeur à supprimer
     */
    void deletePublisher(int publisherId);
}
