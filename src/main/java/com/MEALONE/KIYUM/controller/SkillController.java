package com.MEALONE.KIYUM.controller;

import com.MEALONE.KIYUM.model.Skill;
import com.MEALONE.KIYUM.repository.SkillRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
public class SkillController {
    private final SkillRepository skillRepository;

    public SkillController(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    @GetMapping("/skills")
    public String skills(Model model) {
    List<Skill> skills = skillRepository.findAll();
    model.addAttribute("skills", skills);
        return "skills";
    }

    @PostMapping("/skills")
    public String addSkill(@ModelAttribute Skill skill){
        skill.setCurrent(0);
        skillRepository.save(skill);
        return "redirect:/skills";
    }

    @PostMapping("/skills/{id}/progress")
    public String addSkillProgress(@RequestParam int current, @PathVariable Long id){
        Skill skill=skillRepository.findById(id).orElseThrow();
        skill.setCurrent(current);
        skillRepository.save(skill);
        return "redirect:/skills";
    }

    @PostMapping("/skills/{id}/delete")
    public String deleteSkill(@PathVariable Long id){
        skillRepository.deleteById(id);
        return "redirect:/skills";
    }

}
