package com.example.bookcrud.ui;

import com.example.bookcrud.model.Book;
import com.example.bookcrud.model.Genre;
import com.example.bookcrud.service.BookService;
import com.example.bookcrud.service.ValidationException;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.LinkedHashMap;
import java.util.Map;

public class BookFormDialog extends Dialog<Book> {

    private static final Map<Genre, String> GENRE_RU = new LinkedHashMap<>();
    static {
        GENRE_RU.put(Genre.FICTION, "Художественная литература");
        GENRE_RU.put(Genre.NON_FICTION, "Документальная");
        GENRE_RU.put(Genre.SCIENCE, "Наука");
        GENRE_RU.put(Genre.FANTASY, "Фэнтези");
        GENRE_RU.put(Genre.DETECTIVE, "Детектив");
        GENRE_RU.put(Genre.BIOGRAPHY, "Биография");
        GENRE_RU.put(Genre.OTHER, "Другое");
    }

    public BookFormDialog(Book existing, BookService service) {
        setTitle(existing == null ? "Новая книга" : "Редактирование книги");

        TextField titleField = new TextField(existing == null ? "" : existing.getTitle());
        TextField authorField = new TextField(existing == null ? "" : existing.getAuthor());
        TextArea descArea = new TextArea(existing == null ? "" : existing.getDescription());
        descArea.setPrefRowCount(3);

        ComboBox<Genre> genreBox = new ComboBox<>();
        genreBox.getItems().setAll(Genre.values());
        genreBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Genre g) {
                return g == null ? "" : GENRE_RU.getOrDefault(g, g.name());
            }

            @Override
            public Genre fromString(String s) {
                return null;
            }
        });
        if (existing != null) genreBox.setValue(existing.getGenre());

        TextField yearField = new TextField(existing == null ? "" : String.valueOf(existing.getYear()));

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Название:"), 0, 0); grid.add(titleField, 1, 0);
        grid.add(new Label("Автор:"), 0, 1);    grid.add(authorField, 1, 1);
        grid.add(new Label("Описание:"), 0, 2); grid.add(descArea, 1, 2);
        grid.add(new Label("Жанр:"), 0, 3);     grid.add(genreBox, 1, 3);
        grid.add(new Label("Год:"), 0, 4);      grid.add(yearField, 1, 4);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                Book temp = existing == null ? new Book() : existing;
                temp.setTitle(titleField.getText().trim());
                temp.setAuthor(authorField.getText().trim());
                temp.setDescription(descArea.getText());
                temp.setGenre(genreBox.getValue());
                try {
                    temp.setYear(Integer.parseInt(yearField.getText().trim()));
                } catch (NumberFormatException ex) {
                    throw new ValidationException("Год должен быть числом");
                }
                service.validate(temp);
            } catch (ValidationException ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
                event.consume();
            }
        });

        setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            Book b = existing == null ? new Book() : existing;
            b.setTitle(titleField.getText().trim());
            b.setAuthor(authorField.getText().trim());
            b.setDescription(descArea.getText());
            b.setGenre(genreBox.getValue());
            b.setYear(Integer.parseInt(yearField.getText().trim()));
            return b;
        });
    }
}