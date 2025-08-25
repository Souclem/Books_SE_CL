/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package be.isl.books.ui.viewConsole;

import be.isl.books.ui.*;
import be.isl.books.viewmodel.MainViewModel;

import java.util.List;

/**
 *
 * @author lonne
 */
public class MainViewConsole implements IMainView {

    MainViewModel model;
    IAuthorView authorView;
    IBookView bookView;
    ICommentView commentView;
    IPublisherView publisherView;

    public MainViewConsole(MainViewModel model,IAuthorView authorView, IBookView bookView, ICommentView commentView, IPublisherView publisherView) {
        this.model = model;
        this.authorView = authorView;
        this.bookView = bookView;
        this.commentView = commentView;
        this.publisherView = publisherView;
    }
    @Override
    public void start() {
        List<String> options = List.of(
                "Gérer les auteurs",
                "Gérer les livres",
                "Gérer les Commentaires",
                "Gérer les éditeurs",
                "Quitter"
        );
        int choice = 0;
        do {
            choice = ConsoleUtil.askMenuChoice("=== MENU PRINCIPAL ===", options);
            switch (choice) {
                case 1 -> authorView.start();
                case 2 -> bookView.start();
                case 3 -> commentView.start();
                case 4 -> publisherView.start();
                case 0 -> System.out.println("Au revoir !");
            }
        } while (choice != 0);
    }

    @Override
    public void displayMainMenu() {
        System.out.println("=== MENU PRINCIPAL ===");
        System.out.println("1. Gérer les auteurs");
        System.out.println("2. Gérer les livres");
        System.out.println("3. Gérer les éditeurs");
        System.out.println("0. Quitter");
    }

    @Override
    public void handleUserChoice() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }



}
