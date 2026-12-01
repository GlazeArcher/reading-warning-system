package com.seth.reading.service;

import com.seth.reading.common.PageResult;
import com.seth.reading.entity.Book;
import com.seth.reading.entity.BookPageQuery;
import com.seth.reading.mapper.BookMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookMapper bookMapper;

    public BookService(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    public PageResult<Book> page(BookPageQuery query) {
        Long total = bookMapper.count(query);
        List<Book> records = bookMapper.findPage(query);
        return new PageResult<>(total, records);
    }

    public Book getById(Long id) {
        return bookMapper.findById(id);
    }

    public boolean add(Book book) {
        return bookMapper.insert(book);
    }

    public boolean update(Book book) {
        return bookMapper.update(book);
    }

    public boolean deleteById(Long id) {
        return bookMapper.deleteById(id);
    }

    public List<String> getAllCategories() {
        return bookMapper.findAllCategories();
    }

    public List<String> getAllAuthors() {
        return bookMapper.findAllAuthors();
    }

    public List<Book> list() {
        return bookMapper.findAll();
    }
}