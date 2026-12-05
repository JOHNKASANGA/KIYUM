package com.MEALONE.KIYUM.repository;

import com.MEALONE.KIYUM.model.Book;
import com.MEALONE.KIYUM.model.BookStatus;
import com.MEALONE.KIYUM.model.Opportunity;
import com.MEALONE.KIYUM.model.OpportunityStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {


    List<Book> findByStatusInOrderByTitleAsc(List<BookStatus> bookStatusList);
}
