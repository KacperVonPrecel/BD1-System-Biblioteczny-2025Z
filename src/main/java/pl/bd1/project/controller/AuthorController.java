package pl.bd1.project.controller;

import lombok.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import pl.bd1.project.entity.Author;
import pl.bd1.project.repository.AuthorRepository;

@Controller
public class AuthorController {
    private final AuthorRepository authorRepository;

    public AuthorController(@NonNull AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @GetMapping("/authors")
    public String showAuthors(@NonNull Model model) {
        model.addAttribute("authors", authorRepository.findAll());
        return "authors";
    }

    @GetMapping("/authors/add")
    public String showAddAuthorForm(@NonNull Model model) {
        model.addAttribute("author", new Author());
        return "authorForm";
    }

    @PostMapping("/authors/add")
    public String addAuthor(@ModelAttribute("author")
                                @NonNull Author author)
    {
        authorRepository.save(author);
        return "redirect:/author";
    }
}
