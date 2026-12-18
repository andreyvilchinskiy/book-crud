package com.example.bookcrud.dao;

import com.example.bookcrud.dao.impl.BookDaoImpl;
import com.example.bookcrud.db.Database;
import com.example.bookcrud.model.Book;
import com.example.bookcrud.model.Genre;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookDaoImplTest {

    private BookDaoImpl dao;

    @BeforeAll
    static void setupDb() {
        Database.configure(
                "jdbc:h2:mem:booktest;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                "sa", "");
        Database.initSchema();
    }

    @BeforeEach
    void reset() {
        dao = new BookDaoImpl();
        try (var c = Database.getConnection();
             var s = c.createStatement()) {
            s.execute("DELETE FROM books");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Book newBook(String title) {
        Book b = new Book();
        b.setTitle(title);
        b.setAuthor("Автор Авторович");
        b.setDescription("desc");
        b.setGenre(Genre.FICTION);
        b.setYear(2020);
        return b;
    }

    @Test
    void create_and_findById() {
        Book created = dao.create(newBook("Тестовая книга"));
        assertNotNull(created.getId());
        assertNotNull(created.getCreatedAt());

        var found = dao.findById(created.getId());
        assertTrue(found.isPresent());
        assertEquals("Тестовая книга", found.get().getTitle());
    }

    @Test
    void findAll_pagination_and_search() {
        for (int i = 0; i < 15; i++) {
            dao.create(newBook("Книга " + i));
        }

        List<Book> page1 = dao.findAll(null, null, 0, 10, "title", true);
        assertEquals(10, page1.size());

        List<Book> page2 = dao.findAll(null, null, 10, 10, "title", true);
        assertEquals(5, page2.size());

        assertEquals(15, dao.count(null, null));

        List<Book> search = dao.findAll("Книга 1", null, 0, 10, "title", true);
        assertFalse(search.isEmpty());
        search.forEach(b -> assertTrue(b.getTitle().contains("Книга 1")));
    }

    @Test
    void filterByGenre() {
        Book b1 = newBook("Фантастика 1");
        b1.setGenre(Genre.FANTASY);
        dao.create(b1);

        Book b2 = newBook("Детектив 1");
        b2.setGenre(Genre.DETECTIVE);
        dao.create(b2);

        List<Book> result = dao.findAll(null, "FANTASY", 0, 10, "title", true);
        assertEquals(1, result.size());
        assertEquals(Genre.FANTASY, result.getFirst().getGenre());
    }

    @Test
    void update_changesTitleAndTimestamp() throws InterruptedException {
        Book b = dao.create(newBook("Старое название"));
        var oldUpdated = b.getUpdatedAt();
        Thread.sleep(5);
        b.setTitle("Новое название");
        dao.update(b);

        var updated = dao.findById(b.getId()).orElseThrow();
        assertEquals("Новое название", updated.getTitle());
        assertTrue(updated.getUpdatedAt().isAfter(oldUpdated));
    }

    @Test
    void delete_removesEntity() {
        Book b = dao.create(newBook("Удаляемая"));
        assertTrue(dao.delete(b.getId()));
        assertTrue(dao.findById(b.getId()).isEmpty());
        assertFalse(dao.delete(UUID.randomUUID()));
    }
}