package com.MEALONE.KIYUM.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name="opportunities")
public class Opportunity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OpportunityKind kind;
    // application links can be longer than 255 characters
    @Column(nullable = false, columnDefinition = "text")
    private String link;
    private LocalDate deadline;
    @Column(nullable = false,columnDefinition = "text")
    private String whyFits;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OpportunityStatus status;

    public Opportunity() {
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

    public OpportunityKind getKind() {
        return kind;
    }

    public void setKind(OpportunityKind kind) {
        this.kind = kind;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public OpportunityStatus getStatus() {
        return status;
    }

    public void setStatus(OpportunityStatus status) {
        this.status = status;
    }

    public String getWhyFits() {
        return whyFits;
    }

    public void setWhyFits(String whyFits) {
        this.whyFits = whyFits;
    }
}

