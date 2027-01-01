package com.MEALONE.KIYUM.controller;


import com.MEALONE.KIYUM.model.Report;
import com.MEALONE.KIYUM.repository.ReportRepository;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ReportController {
    private final ReportRepository reportRepository;

    public ReportController(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Transactional(readOnly = true)
    @GetMapping("/reports")
    public String reports(Model model) {
        List<Report> reports = reportRepository.findAllByOrderByMonthDesc();
        model.addAttribute("reports", reports);
        return "reports";
    }
}
