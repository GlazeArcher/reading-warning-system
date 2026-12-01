package com.seth.reading.controller;

import com.seth.reading.common.PageResult;
import com.seth.reading.common.Result;
import com.seth.reading.entity.Book;
import com.seth.reading.entity.BookPageQuery;
import com.seth.reading.service.BookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/book")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/list")
    public Result<List<Book>> list() {
        return Result.success(bookService.list());
    }

    @GetMapping("/page")
    public Result<PageResult<Book>> page(BookPageQuery query) {
        return Result.success(bookService.page(query));
    }

    @GetMapping("/{id}")
    public Result<Book> getById(@PathVariable Long id) {
        Book book = bookService.getById(id);
        if (book == null) {
            return Result.error("图书不存在");
        }
        return Result.success(book);
    }

    @PostMapping
    public Result<String> add(@RequestBody Book book) {
        boolean success = bookService.add(book);
        if (!success) {
            return Result.error("新增图书失败");
        }
        return Result.success("新增图书成功", null);
    }

    @PutMapping
    public Result<String> update(@RequestBody Book book) {
        if (book.getId() == null) {
            return Result.error("图书ID不能为空");
        }
        boolean success = bookService.update(book);
        if (!success) {
            return Result.error("修改图书失败");
        }
        return Result.success("修改图书成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = bookService.deleteById(id);
        if (!success) {
            return Result.error("删除图书失败");
        }
        return Result.success("删除图书成功", null);
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        return Result.success(bookService.getAllCategories());
    }

    @GetMapping("/authors")
    public Result<List<String>> getAuthors() {
        return Result.success(bookService.getAllAuthors());
    }
}