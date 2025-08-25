package be.isl.books.viewmodel;

import be.isl.books.business.IPublisherRepository;
import be.isl.books.business.IBookRepository;
import be.isl.books.entity.Publisher;
import be.isl.books.entity.Book;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class PublisherViewModel {

    private final IPublisherRepository publisherRepository;
    private final IBookRepository bookRepository;

    public PublisherViewModel(IPublisherRepository publisherRepository, IBookRepository bookRepository) {
        this.publisherRepository = publisherRepository;
        this.bookRepository = bookRepository;
    }

    public List<Publisher> getAllPublishers() {
        try {
            return publisherRepository.getAll();
        } catch (Exception e) {
            System.err.println("Error retrieving publishers: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Publisher> searchByCriteria(Map<Field, String> criteria) {
        try {
            return publisherRepository.searchByCriteria(criteria);
        } catch (Exception e) {
            System.err.println("Error searching publishers by criteria: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public void insert(Publisher publisher) {
        try {
            publisherRepository.insert(publisher);
        } catch (Exception e) {
            System.err.println("Error inserting publisher: " + e.getMessage());
        }
    }

    public void updatePublisher(int publisherId, Field key, Object value) {
        try {
            publisherRepository.update(publisherId, key, value);
        } catch (Exception e) {
            System.err.println("Error updating publisher: " + e.getMessage());
        }
    }

    public void deletePublisher(int publisherId) {
        try {
            publisherRepository.deletePublisher(publisherId);
        } catch (Exception e) {
            System.err.println("Error deleting publisher: " + e.getMessage());
        }
    }

    public List<Book> getBooksByPublisher(int publisherId) {
        try {
            // Suppose que bookRepository a une méthode pour récupérer les livres par publisherId
            return bookRepository.searchByCriteria(
                Map.of(Book.class.getDeclaredField("publisherId"), String.valueOf(publisherId))
            );
        } catch (Exception e) {
            System.err.println("Error retrieving books by publisher: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public void deleteBookFromPublisher(int idPublisher, int idBook) {
        try {
            bookRepository.update(idBook, Book.class.getDeclaredField("publisherId"), null);
        } catch (Exception e) {
            System.err.println("Error deleting book from publisher: " + e.getMessage());
        }
    }

    public void addBookToPublisher(int idPublisher, int idBook) {
        try {
            bookRepository.update(idBook, Book.class.getDeclaredField("publisherId"), idPublisher);
        } catch (Exception e) {
            System.err.println("Error adding book to publisher: " + e.getMessage());
        }
    }

    public List<Book> getAllBooks() {
        try {
            return bookRepository.getAllBooks();
        } catch (Exception e) {
            System.err.println("Error retrieving all books: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
