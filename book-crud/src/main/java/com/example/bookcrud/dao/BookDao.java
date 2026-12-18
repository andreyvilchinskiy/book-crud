package com.example.bookcrud.dao;

import com.example.bookcrud.model.Book;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookDao {
    Book create(Book book);
    Optional<Book> findById(UUID id);
    List<Book> findAll(String search, String genre, int offset, int limit, String sortBy, boolean asc);
    long count(String search, String genre);
    Book update(Book book);
    boolean delete(UUID id);
    boolean existsByTitleAndAuthor(String title, String author, UUID excludeId);
}