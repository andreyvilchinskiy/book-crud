package com.example.bookcrud.ui;

import com.example.bookcrud.model.Book;
import com.example.bookcrud.service.BookService;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MainView extends BorderPane {

    private static final Map<String, String> GENRE_RU = new LinkedHashMap<>();
    static {
        GENRE_RU.put("FICTION", "Художественная литература");
        GENRE_RU.put("NON_FICTION", "Документальная");
        GENRE_RU.put("SCIENCE", "Наука");
        GENRE_RU.put("FANTASY", "Фэнтези");
        GENRE_RU.put("DETECTIVE", "Детектив");
        GENRE_RU.put("BIOGRAPHY", "Биография");
        GENRE_RU.put("OTHER", "Другое");
    }

    private static final Map<String, String> COLUMN_TO_SORT = Map.of(
            "title", "title",
            "author", "author",
            "year", "year",
            "created", "created_at"
    );

    private final BookService service;
    private final ObservableList<Book> data = FXCollections.observableArrayList();
    private final TableView<Book> table = new TableView<>(data);

    private final TextField searchField = new TextField();
    private final ComboBox<String> genreFilter = new ComboBox<>();

    private final Label pageLabel = new Label();
    private int page = 1;
    private static final int PAGE_SIZE = 20;

    private String currentSortBy = "created_at";
    private boolean currentAsc = false;
    private boolean sortEventInProgress = false;

    public MainView(BookService service) {
        this.service = service;
        buildUi();
        reload();
    }

    private void buildUi() {
        searchField.setPromptText("Поиск по названию или автору...");
        searchField.setPrefWidth(240);
        searchField.textProperty().addListener((obs, o, n) -> { page = 1; reload(); });

        genreFilter.getItems().add("Все жанры");
        genreFilter.getItems().addAll(GENRE_RU.values());
        genreFilter.setValue("Все жанры");
        genreFilter.setPrefWidth(220);
        genreFilter.setOnAction(e -> { page = 1; reload(); });

        Label filterLabel = new Label("Фильтр:");
        filterLabel.setFont(Font.font("System", FontWeight.BOLD, 13));

        Label searchLabel = new Label("Поиск:");
        searchLabel.setFont(Font.font("System", FontWeight.BOLD, 13));

        HBox searchRow = new HBox(8, searchLabel, searchField, filterLabel, genreFilter);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        VBox topBox = new VBox(8, searchRow);
        topBox.setPadding(new Insets(10));
        topBox.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #d0d0d0; -fx-border-width: 0 0 1 0;");
        setTop(topBox);

        TableColumn<Book, String> titleCol = new TableColumn<>("Название");
        titleCol.setId("title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Book, String> authorCol = new TableColumn<>("Автор");
        authorCol.setId("author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));

        TableColumn<Book, String> genreCol = new TableColumn<>("Жанр");
        genreCol.setId("genre");
        genreCol.setCellValueFactory(c -> new SimpleStringProperty(genreToRu(c.getValue().getGenre().name())));
        genreCol.setSortable(false);

        TableColumn<Book, Integer> yearCol = new TableColumn<>("Год");
        yearCol.setId("year");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));

        TableColumn<Book, String> createdCol = new TableColumn<>("Создано");
        createdCol.setId("created");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        createdCol.setCellValueFactory(c -> new SimpleObjectProperty<>(
                c.getValue().getCreatedAt().format(fmt)));

        table.getColumns().addAll(List.of(titleCol, authorCol, genreCol, yearCol, createdCol));
        table.setPlaceholder(new Label("Нет данных"));

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        table.setSortPolicy(tv -> {
            if (sortEventInProgress) return true;
            if (tv.getSortOrder().isEmpty()) return true;

            TableColumn<Book, ?> col = tv.getSortOrder().getFirst();
            String field = COLUMN_TO_SORT.get(col.getId());
            if (field == null) return false;

            boolean asc = col.getSortType() == TableColumn.SortType.ASCENDING;
            currentSortBy = field;
            currentAsc = asc;

            sortEventInProgress = true;
            Platform.runLater(() -> {
                reload();
                sortEventInProgress = false;
            });
            return true;
        });

        createdCol.setSortType(TableColumn.SortType.DESCENDING);
        table.getSortOrder().add(createdCol);

        setBottom(buildBottomBar());
        setCenter(table);
    }

    private HBox buildBottomBar() {
        HBox pager = createPager();

        Button newBtn = new Button("Создать");
        Button editBtn = new Button("Редактировать");
        Button deleteBtn = new Button("Удалить");
        newBtn.setOnAction(e -> onCreate());
        editBtn.setOnAction(e -> onEdit());
        deleteBtn.setOnAction(e -> onDelete());

        HBox actions = new HBox(8, newBtn, editBtn, deleteBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bottom = new HBox(10, pager, spacer, actions);
        bottom.setPadding(new Insets(10));
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #d0d0d0; -fx-border-width: 1 0 0 0;");
        return bottom;
    }

    private HBox createPager() {
        Button prev = new Button("← Назад");
        Button next = new Button("Вперёд →");

        prev.setOnAction(e -> {
            if (page > 1) {
                page--;
                reload();
            }
        });

        next.setOnAction(e -> {
            long total = service.count(searchField.getText(),
                    "Все жанры".equals(genreFilter.getValue()) ? null : genreFromRu(genreFilter.getValue()));
            long pages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
            if (page < pages) {
                page++;
                reload();
            }
        });

        HBox pager = new HBox(8, prev, pageLabel, next);
        pager.setAlignment(Pos.CENTER_LEFT);
        return pager;
    }

    private String genreToRu(String genre) {
        return GENRE_RU.getOrDefault(genre, genre);
    }

    private String genreFromRu(String ru) {
        for (var entry : GENRE_RU.entrySet()) {
            if (entry.getValue().equals(ru)) return entry.getKey();
        }
        return null;
    }

    private void reload() {
        String search = searchField.getText();
        String genreRu = genreFilter.getValue();
        String genre = "Все жанры".equals(genreRu) ? null : genreFromRu(genreRu);

        long total = service.count(search, genre);
        long pages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        if (page < 1) page = 1;
        if (page > pages) page = (int) pages;

        var list = service.list(search, genre, page, PAGE_SIZE, currentSortBy, currentAsc);
        data.setAll(list);
        pageLabel.setText("Страница " + page + " / " + pages + " (всего: " + total + ")");
    }

    private void onCreate() {
        BookFormDialog d = new BookFormDialog(null, service);
        Optional<Book> res = d.showAndWait();
        res.ifPresent(b -> { service.create(b); reload(); });
    }

    private void onEdit() {
        Book sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { info(); return; }
        BookFormDialog d = new BookFormDialog(sel, service);
        Optional<Book> res = d.showAndWait();
        res.ifPresent(b -> { service.update(b); reload(); });
    }

    private void onDelete() {
        Book sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { info(); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить книгу «" + sel.getTitle() + "»?", ButtonType.YES, ButtonType.NO);
        a.setHeaderText("Подтверждение удаления");
        a.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) { service.delete(sel.getId()); reload(); }
        });
    }

    private void info() {
        new Alert(Alert.AlertType.INFORMATION, "Выберите книгу", ButtonType.OK).showAndWait();
    }
}