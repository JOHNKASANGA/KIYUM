package com.MEALONE.KIYUM.repository;

import com.MEALONE.KIYUM.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}
