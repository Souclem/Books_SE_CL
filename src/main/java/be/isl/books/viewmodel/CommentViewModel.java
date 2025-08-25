package be.isl.books.viewmodel;

import be.isl.books.business.IBookRepository;
import be.isl.books.business.ICommentRepository;
import be.isl.books.entity.Book;
import be.isl.books.entity.Comment;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class CommentViewModel {

    private final ICommentRepository commentRepository ;
    private final IBookRepository bookRepository;

    public CommentViewModel(ICommentRepository commentRepository, IBookRepository bookRepository) {
        this.commentRepository = commentRepository;
        this.bookRepository = bookRepository;
    }

    public List<Comment> getAllComments() {
        try {
            return commentRepository.getAll();
        } catch (Exception e) {
            System.err.println("Error retrieving comments: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Comment> getCommentsByAuthor(int idAuthor) {
        try {
            return commentRepository.getCommentsByAuthor(idAuthor);
        } catch (Exception e) {
            System.err.println("Error retrieving comments by author: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Comment> getCommentsByPublisher(int idPublisher) {
        try {
            return commentRepository.getCommentsByPublisher(idPublisher);
        } catch (Exception e) {
            System.err.println("Error retrieving comments by publisher: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public void insert(Comment comment) {
        try {
            commentRepository.insert(comment);
        } catch (Exception e) {
            System.err.println("Error inserting comment: " + e.getMessage());
        }
    }

    public List<Comment> searchByCriteria(Map<Field, String> pkField) {
        try {
            return commentRepository.searchByCriteria(pkField);
        } catch (Exception e) {
            System.err.println("Error searching comments by criteria: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public void updateComment(Integer id, Field key, Object value) {
        try {
            commentRepository.update(id, key, value);
        } catch (Exception e) {
            System.err.println("Error updating comment: " + e.getMessage());
        }
    }

    public void deleteComment(int idComment) {
        try {
            commentRepository.deleteComment(idComment);
        } catch (Exception e) {
            System.err.println("Error deleting comment: " + e.getMessage());
        }
    }

    public List<Book> getAllBooks() {
        try {
            return bookRepository.getAllBooks();
        } catch (Exception e) {
            System.err.println("Error retrieving books: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
