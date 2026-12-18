package com.example.bookcrud.service;

import com.example.bookcrud.dao.BookDao;
import com.example.bookcrud.model.Book;
import com.example.bookcrud.model.Genre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceTest {

    private BookDao dao;
    private BookService service;

    @BeforeEach
    void setUp() {
        dao = mock(BookDao.class);
        service = new BookService(dao);
    }

    private Book validBook() {
        Book b = new Book();
        b.setTitle("Война и мир");
        b.setAuthor("Лев Толстой");
        b.setDescription("Роман-эпопея");
        b.setGenre(Genre.FICTION);
        b.setYear(1869);
        return b;
    }

    @Test
    void create_validBook_callsDao() {
        Book b = validBook();
        when(dao.create(b)).thenReturn(b);
        Book result = service.create(b);
        assertSame(b, result);
        verify(dao).create(b);
    }

    @Test
    void create_shortTitle_throws() {
        Book b = validBook();
        b.setTitle("ab");
        assertThrows(ValidationException.class, () -> service.create(b));
        verifyNoInteractions(dao);
    }

    @Test
    void create_longTitle_throws() {
        Book b = validBook();
        b.setTitle("x".repeat(101));
        assertThrows(ValidationException.class, () -> service.create(b));
    }

    @Test
    void create_shortAuthor_throws() {
        Book b = validBook();
        b.setAuthor("ab");
        assertThrows(ValidationException.class, () -> service.create(b));
    }

    @Test
    void create_longDescription_throws() {
        Book b = validBook();
        b.setDescription("x".repeat(256));
        assertThrows(ValidationException.class, () -> service.create(b));
    }

    @Test
    void create_nullGenre_throws() {
        Book b = validBook();
        b.setGenre(null);
        assertThrows(ValidationException.class, () -> service.create(b));
    }

    @Test
    void create_badYear_throws() {
        Book b = validBook();
        b.setYear(-1);
        assertThrows(ValidationException.class, () -> service.create(b));
    }

    @Test
    void update_withoutId_throws() {
        Book b = validBook();
        assertThrows(ValidationException.class, () -> service.update(b));
    }

    @Test
    void update_valid_callsDao() {
        Book b = validBook();
        b.setId(UUID.randomUUID());
        when(dao.update(b)).thenReturn(b);
        assertSame(b, service.update(b));
        verify(dao).update(b);
    }

    @Test
    void findById_delegates() {
        UUID id = UUID.randomUUID();
        when(dao.findById(id)).thenReturn(Optional.empty());
        assertTrue(service.findById(id).isEmpty());
    }

    @Test
    void delete_delegates() {
        UUID id = UUID.randomUUID();
        when(dao.delete(id)).thenReturn(true);
        assertTrue(service.delete(id));
    }

    @Test
    void create_duplicate_throws() {
        Book b = validBook();
        when(dao.existsByTitleAndAuthor(b.getTitle(), b.getAuthor(), null)).thenReturn(true);
        assertThrows(ValidationException.class, () -> service.create(b));
        verify(dao, never()).create(any());
    }

    @Test
    void update_duplicate_throws() {
        Book b = validBook();
        b.setId(UUID.randomUUID());
        when(dao.existsByTitleAndAuthor(b.getTitle(), b.getAuthor(), b.getId())).thenReturn(true);
        assertThrows(ValidationException.class, () -> service.update(b));
        verify(dao, never()).update(any());
    }
}