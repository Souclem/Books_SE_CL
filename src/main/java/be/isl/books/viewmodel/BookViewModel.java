package be.isl.books.viewmodel;

import be.isl.books.business.IAuthorRepository;
import be.isl.books.business.IBookAuthorRepository;
import be.isl.books.business.IBookRepository;
import be.isl.books.entity.Author;
import be.isl.books.entity.Book;
import be.isl.books.ui.IAuthorView;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class BookViewModel {
    private IBookRepository bookRepository;
    private IBookAuthorRepository bookAuthorRepository;
    private IAuthorRepository authorRepository;

    public BookViewModel(IBookRepository bookRepository, IBookAuthorRepository bookAuthorRepository, IAuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.bookAuthorRepository = bookAuthorRepository;
    }

    public List<Book> getAllBooks() {
        try {
            return bookRepository.getAllBooks();
        } catch (Exception e) {
            System.err.println("Error searching books: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Book> searchByCriteria(Map<Field, String> criteria) {
        try {
            return bookRepository.searchByCriteria(criteria);
        } catch (Exception e) {
            System.err.println("Error searching books by criteria: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Author> getAuthorsByBookId(int bookId) {
        try {
            return bookAuthorRepository.getAuthorsByBookId(bookId);
        } catch (Exception e) {
            System.err.println("Error retrieving authors by book ID: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Author> searchByCriteriaOnAuthor(Map<Field, String> criteria) {
        try {
            return authorRepository.searchByCriteria(criteria);
        } catch (Exception e) {
            System.err.println("Error searching authors by criteria: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public void addAuthorToBook(int bookId, int authorId) {
        try {
            bookAuthorRepository.addAuthorToBook(bookId, authorId);
        } catch (Exception e) {
            System.err.println("Error adding author to book: " + e.getMessage());
        }
    }

    public void deleteAuthorFromBook(int bookId, int authorId) {
        try {
            bookAuthorRepository.deleteAuthorFromBook(bookId, authorId);
        } catch (Exception e) {
            System.err.println("Error deleting author from book: " + e.getMessage());
        }
    }

    public boolean isAuthorAlreadyInBook(int bookId, int authorId) {
        try {
            return bookAuthorRepository.isAuthorInBook(bookId, authorId);
        } catch (Exception e) {
            System.err.println("Error checking if author is already in book: " + e.getMessage());
            return false;
        }
    }

    public void insert(Book book) {
        try {
            bookRepository.insert(book);
        } catch (Exception e) {
            System.err.println("Error inserting book: " + e.getMessage());
        }
    }

    public void updateBook(int bookId, Field key, Object value) {
        try {
            bookRepository.update(bookId, key, value);
        } catch (Exception e) {
            System.err.println("Error updating book: " + e.getMessage());
        }
    }

    public void deleteBook(int bookId) {
        try {
            bookRepository.deleteBook(bookId);
        } catch (Exception e) {
            System.err.println("Error deleting book: " + e.getMessage());
        }
    }

    public List<Book> searchBooksByAuthorNameAndBirthDate(String firstName, String lastName, String birthDateStr) {
        try {
            return bookRepository.searchBooksByAuthorNameAndBirthDate(firstName, lastName, birthDateStr);
        } catch (Exception e) {
            System.err.println("Error searching books by author name and birth date: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
