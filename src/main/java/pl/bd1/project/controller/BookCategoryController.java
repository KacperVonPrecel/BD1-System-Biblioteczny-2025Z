package pl.bd1.project.controller;

import lombok.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import pl.bd1.project.entity.BookCategory;
import pl.bd1.project.repository.BookCategoryRepository;

@Controller
public class BookCategoryController {
    private final BookCategoryRepository bookCategoryRepository;

    public BookCategoryController(BookCategoryRepository bookCategoryRepository) {
        this.bookCategoryRepository = bookCategoryRepository;
    }

    @GetMapping("/categories")
    public String showCategories(@NonNull Model model) {
        model.addAttribute("bookCategories", bookCategoryRepository.findAll());
        return "categories";
    }

    @GetMapping("/categories/add")
    public String showAddForm(@NonNull Model model) {
        model.addAttribute("bookCategories", new BookCategory());
        return "categories_add";
    }

    @PostMapping("/categories/add")
    public String addBookCategory(@ModelAttribute BookCategory bookCategory) {
        bookCategoryRepository.save(bookCategory);
        return "redirect:/categories";
    }
}
