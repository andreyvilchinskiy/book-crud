package com.example.bookcrud.dao.impl;

import com.example.bookcrud.dao.BookDao;
import com.example.bookcrud.db.Database;
import com.example.bookcrud.model.Book;
import com.example.bookcrud.model.Genre;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class BookDaoImpl implements BookDao {

    private final ConnectionProvider provider;

    public interface ConnectionProvider {
        Connection get() throws SQLException;
    }

    public BookDaoImpl() { this(Database::getConnection); }
    public BookDaoImpl(ConnectionProvider provider) { this.provider = provider; }

    @Override
    public Book create(Book book) {
        String sql = "INSERT INTO books (id, title, author, description, genre, publish_year, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        if (book.getId() == null) book.setId(UUID.randomUUID());
        LocalDateTime now = LocalDateTime.now();
        book.setCreatedAt(now);
        book.setUpdatedAt(now);

        try (Connection c = provider.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, book.getId());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getDescription());
            ps.setString(5, book.getGenre().name());
            ps.setInt(6, book.getYear());
            ps.setTimestamp(7, Timestamp.valueOf(book.getCreatedAt()));
            ps.setTimestamp(8, Timestamp.valueOf(book.getUpdatedAt()));
            ps.executeUpdate();
            return book;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка создания книги", e);
        }
    }

    @Override
    public Optional<Book> findById(UUID id) {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection c = provider.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка чтения книги", e);
        }
    }

    @Override
    public List<Book> findAll(String search, String genre, int offset, int limit,
                              String sortBy, boolean asc) {
        StringBuilder sql = new StringBuilder("SELECT * FROM books WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(title) LIKE ? OR LOWER(author) LIKE ?)");
            String like = "%" + search.toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }
        if (genre != null && !genre.isBlank()) {
            sql.append(" AND genre = ?");
            params.add(genre);
        }
        String column = switch (sortBy == null ? "created_at" : sortBy) {
            case "title" -> "title";
            case "author" -> "author";
            case "year" -> "publish_year";
            default -> "created_at";
        };
        sql.append(" ORDER BY ").append(column).append(asc ? " ASC" : " DESC");
        sql.append(" LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<Book> result = new ArrayList<>();
        try (Connection c = provider.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка выборки книг", e);
        }
    }

    @Override
    public long count(String search, String genre) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM books WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(title) LIKE ? OR LOWER(author) LIKE ?)");
            String like = "%" + search.toLowerCase() + "%";
            params.add(like); params.add(like);
        }
        if (genre != null && !genre.isBlank()) {
            sql.append(" AND genre = ?");
            params.add(genre);
        }
        try (Connection c = provider.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка подсчёта книг", e);
        }
    }

    @Override
    public Book update(Book book) {
        String sql = "UPDATE books SET title=?, author=?, description=?, genre=?, publish_year=?, updated_at=? WHERE id=?";
        book.setUpdatedAt(LocalDateTime.now());
        try (Connection c = provider.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getDescription());
            ps.setString(4, book.getGenre().name());
            ps.setInt(5, book.getYear());
            ps.setTimestamp(6, Timestamp.valueOf(book.getUpdatedAt()));
            ps.setObject(7, book.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new RuntimeException("Книга не найдена: " + book.getId());
            return book;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка обновления книги", e);
        }
    }

    @Override
    public boolean delete(UUID id) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection c = provider.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления книги", e);
        }
    }

    @Override
    public boolean existsByTitleAndAuthor(String title, String author, UUID excludeId) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM books WHERE LOWER(title) = LOWER(?) AND LOWER(author) = LOWER(?)");
        if (excludeId != null) {
            sql.append(" AND id <> ?");
        }
        try (Connection c = provider.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setString(1, title);
            ps.setString(2, author);
            if (excludeId != null) ps.setObject(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка проверки дубликата", e);
        }
    }

    private Book map(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getObject("id", UUID.class));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setDescription(rs.getString("description"));
        b.setGenre(Genre.valueOf(rs.getString("genre")));
        b.setYear(rs.getInt("publish_year"));
        b.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        b.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return b;
    }
}