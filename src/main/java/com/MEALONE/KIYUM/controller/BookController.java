package com.MEALONE.KIYUM.controller;

import com.MEALONE.KIYUM.model.Book;
import com.MEALONE.KIYUM.model.BookStatus;
import com.MEALONE.KIYUM.repository.BookRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
public class BookController {
    private final BookRepository bookRepository;

    public BookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }
    @Transactional(readOnly = true)
    @GetMapping("/books")
    public String book(Model model) {
        List<BookStatus> bookStatusList=List.of(BookStatus.WANT,BookStatus.READING);
        List<Book> bookList=bookRepository.findByStatusInOrderByTitleAsc(bookStatusList);
        model.addAttribute("books",bookList);
        return "books";
    }
    @PostMapping("/books")
    public String addBook(@ModelAttribute Book book) {
        book.setStatus(BookStatus.WANT);
        bookRepository.save(book);
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/status")
    public String updateBookStatus(@PathVariable Long id, @RequestParam BookStatus status) {
        Book book=bookRepository.findById(id).orElseThrow();
        book.setStatus(status);
        bookRepository.save(book);
        return "redirect:/books";
    }
}
