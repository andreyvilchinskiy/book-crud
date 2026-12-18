package com.example.bookcrud;

import com.example.bookcrud.dao.impl.BookDaoImpl;
import com.example.bookcrud.db.Database;
import com.example.bookcrud.service.BookService;
import com.example.bookcrud.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Database.initSchema();
        BookService service = new BookService(new BookDaoImpl());
        MainView root = new MainView(service);
        stage.setTitle("Библиотека книг — CRUD");
        stage.setScene(new Scene(root, 950, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}