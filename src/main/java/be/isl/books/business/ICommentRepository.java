/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package be.isl.books.business;

import be.isl.books.entity.Comment;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * Interface du repository pour la gestion des commentaires.
 * Permet d'effectuer les opérations CRUD et de recherche sur les commentaires.
 * @author lonne
 */
public interface ICommentRepository {

    /**
     * Retourne tous les commentaires.
     * @return liste des commentaires
     */
    List<Comment> getAll();

    /**
     * Retourne les commentaires associés à un auteur.
     * @param idAuthor id de l'auteur
     * @return liste des commentaires
     */
    List<Comment> getCommentsByAuthor(int idAuthor);

    /**
     * Retourne les commentaires associés à un éditeur.
     * @param idPublisher id de l'éditeur
     * @return liste des commentaires
     */
    List<Comment> getCommentsByPublisher(int idPublisher);

    /**
     * Insère un commentaire en base.
     * @param comment le commentaire à insérer
     */
    void insert(Comment comment);

    /**
     * Recherche des commentaires selon des critères.
     * @param pkField map de critères (champ, valeur)
     * @return liste des commentaires correspondants
     */
    List<Comment> searchByCriteria(Map<Field, String> pkField);


    /**
     * Met à jour un champ d'un commentaire.
     * @param commentId id du commentaire
     * @param key champ à modifier
     * @param value nouvelle valeur
     */
    void update(int commentId, Field key, Object value);

    /**
     * Supprime un commentaire par son id.
     * @param idComment id du commentaire à supprimer
     */
    void deleteComment(int idComment);
}
