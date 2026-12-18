package com.example.bookcrud.service;

import com.example.bookcrud.dao.BookDao;
import com.example.bookcrud.model.Book;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class BookService {

    private final BookDao dao;

    public BookService(BookDao dao) {
        this.dao = dao;
    }

    public Book create(Book book) {
        validate(book);
        return dao.create(book);
    }

    public Book update(Book book) {
        validate(book);
        if (book.getId() == null) {
            throw new ValidationException("ID обязателен");
        }
        return dao.update(book);
    }

    public Optional<Book> findById(UUID id) {
        return dao.findById(id);
    }

    public List<Book> list(String search, String genre, int page, int pageSize,
                           String sortBy, boolean asc) {
        int offset = Math.max(0, (page - 1) * pageSize);
        return dao.findAll(search, genre, offset, pageSize, sortBy, asc);
    }

    public long count(String search, String genre) {
        return dao.count(search, genre);
    }

    public boolean delete(UUID id) {
        return dao.delete(id);
    }

    public void validate(Book book) {
        if (book == null) {
            throw new ValidationException("Книга не может быть null");
        }

        String title = book.getTitle();
        if (title == null || title.trim().length() < 3 || title.trim().length() > 100) {
            throw new ValidationException("Название должно быть от 3 до 100 символов");
        }

        String author = book.getAuthor();
        if (author == null || author.trim().length() < 3 || author.trim().length() > 50) {
            throw new ValidationException("Автор должен быть от 3 до 50 символов");
        }

        String desc = book.getDescription();
        if (desc != null && desc.length() > 255) {
            throw new ValidationException("Описание не должно превышать 255 символов");
        }

        if (book.getGenre() == null) {
            throw new ValidationException("Жанр обязателен");
        }

        int year = book.getYear();
        if (year < 0 || year > 2100) {
            throw new ValidationException("Год должен быть в диапазоне 0..2100");
        }

        if (dao.existsByTitleAndAuthor(book.getTitle(), book.getAuthor(), book.getId())) {
            throw new ValidationException("Книга с таким названием и автором уже существует");
        }
    }
}