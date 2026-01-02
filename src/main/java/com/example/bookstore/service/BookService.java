package com.example.bookstore.service;

import com.example.bookstore.model.Book;
import com.example.bookstore.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class BookService {
    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public Book create(Book book) {
        return repository.save(book);
    }

    public Book get(Long id) {
        return repository.findById(id);
    }

    public Collection<Book> list() {
        return repository.findAll();
    }

    public Book update(Long id, Book book) {
        Book existing = repository.findById(id);
        if (existing == null) return null;
        existing.setTitle(book.getTitle());
        existing.setAuthor(book.getAuthor());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(id);
    }

    public void clearAll() {
        repository.clear();
    }
}
