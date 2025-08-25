package be.isl.books.viewmodel;

import be.isl.books.business.IAuthorRepository;
import be.isl.books.business.IBookAuthorRepository;
import be.isl.books.business.IBookRepository;
import be.isl.books.entity.Author;
import be.isl.books.entity.Book;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class AuthorViewModel {
    private final IAuthorRepository authorRepository;
    private final IBookAuthorRepository bookAuthor;
    private final IBookRepository bookRepository;

    public AuthorViewModel(IAuthorRepository authorRepository, IBookAuthorRepository bookAuthor, IBookRepository bookRepository) {

        this.authorRepository = authorRepository;
        this.bookAuthor = bookAuthor;
        this.bookRepository = bookRepository;
    }

    public void insert(Author author) {
        try {
            authorRepository.insert(author);
        } catch (Exception e) {
            System.err.println("Error inserting author: " + e.getMessage());
        }
    }
     public List<Author> getAllAuthors() {
         try {
             return authorRepository.getAll();
         } catch (Exception e) {
             System.err.println("Error retrieving authors: " + e.getMessage());
             return Collections.emptyList();
         }
     }

    public List<Author> searchByCriteria(Map<Field, String> criteria) {
        try {
            return authorRepository.searchByCriteria(criteria);
        } catch (Exception e) {
            System.err.println("Error searching authors by criteria: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    public Map<Book, List<Author>> getBooksByAuthor(int authorId) {
        try {
            return bookAuthor.listBooksByAuthor(authorId);
        } catch (Exception e) {
            System.err.println("Error retrieving books by author: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    public void updateAuthor(int authorId, Field key, Object value) {
        try {
            authorRepository.update(authorId, key, value);
        } catch (Exception e) {
            System.err.println("Error updating author: " + e.getMessage());
        }
    }

    public void deleteAuthor(int idAuthor) {
        try {
            authorRepository.deleteAuthor(idAuthor);
        } catch (Exception e) {
            System.err.println("Error deleting author: " + e.getMessage());
        }
    }

    public void addBookToAuthor() {

    }

    public List<Book> searchByCriteriaOnBook(Map<Field, String> pkField) {
        try {
            return bookRepository.searchByCriteria(pkField);
        } catch (Exception e) {
            System.err.println("Error searching books by criteria: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public void addBookToAuthor(int idAuthor, int idBook) {
    try {
            bookAuthor.addAuthorToBook(idBook, idAuthor);
        } catch (Exception e) {
            System.err.println("Error adding book to author: " + e.getMessage());
        }
    }

    public boolean isBookAlreadyInAuthor(int idAuthor, int idBook) {
    try {
            return bookAuthor.isAuthorInBook(idBook, idAuthor);
        } catch (Exception e) {
            System.err.println("Error checking if book is already in author: " + e.getMessage());
            return false;
        }
    }

    public void deleteBookFromAuthor(int idAuthor, int idBook) {
    try {
            bookAuthor.deleteAuthorFromBook(idBook, idAuthor);
        } catch (Exception e) {
            System.err.println("Error deleting book from author: " + e.getMessage());
        }
    }
}
