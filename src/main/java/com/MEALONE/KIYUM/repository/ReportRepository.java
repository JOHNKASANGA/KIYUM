package com.MEALONE.KIYUM.repository;

import com.MEALONE.KIYUM.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {
    Optional<Report> findByMonth(String month);
    List<Report>findAllByOrderByMonthDesc();
}
