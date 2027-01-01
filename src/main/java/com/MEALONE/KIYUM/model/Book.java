package com.MEALONE.KIYUM.model;

import jakarta.persistence.*;

@Entity
@Table(name="books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;

    private String author;
    @Column(columnDefinition = "text")
    private String reason;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private BookStatus status;
    // where to read or get the book; optional
    @Column(columnDefinition = "text")
    private String link;
    private String fileName;
    private Integer currentPage;
    private Integer totalPages;
    public Book() {
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public BookStatus getStatus() {
        return status;
    }

    public void setStatus(BookStatus status) {
        this.status = status;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }

    // how much of the PDF has been read, 0 to 100
    public int getPercent() {
        if (currentPage == null || totalPages == null || totalPages == 0) return 0;
        return Math.min(100, currentPage * 100 / totalPages);
    }
}
