/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package be.isl.books;

import be.isl.books.business.*;
import be.isl.books.business.psqlDb.*;
import be.isl.books.ui.*;
import be.isl.books.ui.viewConsole.*;
import be.isl.books.viewmodel.*;

import java.sql.Connection;

/**
 *
 * @author lonne
 */
public class Books_SE_CL {

    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
// Repositories
            IAuthorRepository authorRepository = new AuthorRepository(conn);
            IBookRepository bookRepository = new BookRepository(conn);
            ICommentRepository commentRepository = new CommentRepository(conn);
            IPublisherRepository publisherRepository = new PublisherRepository(conn);
            IBookAuthorRepository bookAuthorRepository = new BookAuthorRepository(conn);

            // ViewModels
            MainViewModel mainViewModel = new MainViewModel();
            AuthorViewModel authorViewModel = new AuthorViewModel(authorRepository,bookAuthorRepository,bookRepository);
            BookViewModel bookViewModel = new BookViewModel(bookRepository,bookAuthorRepository, authorRepository);
            CommentViewModel commentViewModel = new CommentViewModel(commentRepository, bookRepository);
            PublisherViewModel publisherViewModel = new PublisherViewModel(publisherRepository, bookRepository);

            // Views
            IAuthorView authorView = new AuthorViewConsole(authorViewModel);
            IBookView bookView = new BookViewConsole(bookViewModel);
            ICommentView commentView = new CommentViewConsole(commentViewModel);
            IPublisherView publisherView = new PublisherViewConsole(publisherViewModel);
            // Main View
            IMainView mainView = new MainViewConsole(
                    mainViewModel,
                    authorView,
                    bookView,
                    commentView,
                    publisherView
            );
            mainView.start();
        } catch (Exception e) {
            System.err.println(" Erreur lors de l'exécution : " + e.getMessage());
        }
    }

}
