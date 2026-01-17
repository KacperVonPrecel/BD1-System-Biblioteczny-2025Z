package pl.bd1.project.controller;

import lombok.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import pl.bd1.project.entity.Language;
import pl.bd1.project.repository.LanguageRepository;

@Controller
public class LanguageController {
    private final LanguageRepository languageRepository;

    public LanguageController(@NonNull LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    @GetMapping("/languages")
    public String showLanguages(@NonNull Model model)
    {
        model.addAttribute("languages", languageRepository.findAll());
        return "languages";
    }

    @GetMapping("/languages/add")
    public String showAddForm(@NonNull Model model) {
        model.addAttribute("language", new Language());
        return "add-language";
    }

    @PostMapping("/languages/add")
    public String saveLanguage(@ModelAttribute Language language) {
        languageRepository.save(language);
        return "redirect:/languages";
    }
}
