package com.MEALONE.KIYUM.controller;

import com.MEALONE.KIYUM.model.Book;
import com.MEALONE.KIYUM.model.BookStatus;
import com.MEALONE.KIYUM.repository.BookRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Controller
public class BookController {
    private final BookRepository bookRepository;
    // folder where uploaded PDFs are kept
    private final Path booksDir;

    // @Value reads kiyum.books-dir from application.properties
    public BookController(BookRepository bookRepository,
                          @Value("${kiyum.books-dir}") String booksDir) {
        this.bookRepository = bookRepository;
        // turn the text into a full folder path
        this.booksDir = Path.of(booksDir).toAbsolutePath();
    }

    @Transactional(readOnly = true)
    @GetMapping("/books")
    public String book(Model model) {
        List<BookStatus> bookStatusList = List.of(BookStatus.WANT, BookStatus.READING);
        List<Book> bookList = bookRepository.findByStatusInOrderByTitleAsc(bookStatusList);
        model.addAttribute("books", bookList);
        return "books";
    }

    @Transactional(readOnly = true)
    @GetMapping("/books/{id}/read")
    public String readBook(@PathVariable Long id, Model model) {
        Book book = bookRepository.findById(id).orElseThrow();
        if (book.getFileName() == null) return "redirect:/books";
        model.addAttribute("book", book);
        return "reader";
    }

    @GetMapping("/books/{id}/file")
    public ResponseEntity<Resource> readBookFile(@PathVariable Long id) {
        String name=id+".pdf";

        Resource resource= new FileSystemResource(booksDir.resolve(name));
        if (!resource.exists()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(resource);
    }

    @PostMapping("/books")
    public String addBook(@ModelAttribute Book book) {
        book.setStatus(BookStatus.WANT);
        bookRepository.save(book);
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/status")
    public String updateBookStatus(@PathVariable Long id, @RequestParam BookStatus status) {
        Book book = bookRepository.findById(id).orElseThrow();
        book.setStatus(status);
        bookRepository.save(book);
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/file")
    public String uploadBook(@PathVariable Long id, @RequestParam MultipartFile file) throws IOException {
        Book book = bookRepository.findById(id).orElseThrow();
        if (file.isEmpty() || !"application/pdf".equals(file.getContentType())){
            return "redirect:/books";
        }
        String name=id+".pdf";
        Files.createDirectories(booksDir);
        file.transferTo(booksDir.resolve(name));
        book.setFileName(name);
        book.setCurrentPage(1);
        book.setTotalPages(null);
        bookRepository.save(book);
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/progress")
    public ResponseEntity<Void> updateBookProgress(@PathVariable Long id, @RequestParam int page, @RequestParam int totalPages) {
        if(page<1||page>totalPages) return ResponseEntity.badRequest().build();
        Book book = bookRepository.findById(id).orElseThrow();
        book.setCurrentPage(page);
        book.setTotalPages(totalPages);
        bookRepository.save(book);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/books/{id}/delete")
    public String deleteBook(@PathVariable Long id) throws IOException {
        bookRepository.deleteById(id);
        String name=id+".pdf";
        Files.deleteIfExists(booksDir.resolve(name));
        return "redirect:/books";
    }
}