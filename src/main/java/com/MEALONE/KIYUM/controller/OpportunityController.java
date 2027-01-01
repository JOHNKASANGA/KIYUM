package com.MEALONE.KIYUM.controller;

import com.MEALONE.KIYUM.model.Opportunity;

import com.MEALONE.KIYUM.model.OpportunityStatus;
import com.MEALONE.KIYUM.repository.OpportunityRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
public class OpportunityController {
    private final OpportunityRepository opportunityRepository;

    public OpportunityController(OpportunityRepository opportunityRepository) {
        this.opportunityRepository = opportunityRepository;


    }

    @Transactional(readOnly = true)
    @GetMapping("/opportunities")
    public String opportunities(Model model) {
        List<OpportunityStatus> activeStatuses = List.of(OpportunityStatus.NEW,OpportunityStatus.APPLYING);
       List<Opportunity>  opportunityList= opportunityRepository.findByStatusInOrderByDeadlineAsc(activeStatuses);
       model.addAttribute("opportunities",opportunityList);
        return "opportunities";
    }

    @PostMapping("/opportunities")
    public String addOpportunity(@ModelAttribute Opportunity opportunity) {
        opportunity.setStatus(OpportunityStatus.NEW);
        opportunityRepository.save(opportunity);
        return "redirect:/opportunities";
    }

    @PostMapping("/opportunities/{id}/status")
    public String opportunityStatus(@PathVariable Long id, @RequestParam OpportunityStatus status) {
        Opportunity opportunity=opportunityRepository.findById(id).orElseThrow();
        opportunity.setStatus(status);
        opportunityRepository.save(opportunity);
        return "redirect:/opportunities";

    }


}
