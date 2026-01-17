package pl.bd1.project.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.bd1.project.entity.*;
import pl.bd1.project.repository.*;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Controller
public class BooksController
{
    private final @NonNull BookRepository bookRepository;
    private final @NonNull BookInfoRepository bookInfoRepository;
    private final @NonNull AuthorRepository authorRepository;
    private final @NonNull BookCategoryRepository bookCategoryRepository;
    private final @NonNull LanguageRepository languageRepository;

    public BooksController(
            @NonNull BookRepository bookRepository,
            @NonNull BookInfoRepository bookInfoRepository,
            @NonNull AuthorRepository authorRepository,
            @NonNull BookCategoryRepository bookCategoryRepository,
            @NonNull LanguageRepository languageRepository)
    {
        this.bookRepository = bookRepository;
        this.bookInfoRepository = bookInfoRepository;
        this.authorRepository = authorRepository;
        this.bookCategoryRepository = bookCategoryRepository;
        this.languageRepository = languageRepository;
    }

    @GetMapping("/books")
    public String showBooks(@NonNull Model model)
    {
        model.addAttribute("books", bookRepository.findAll());
        return "books";
    }

    @GetMapping("/books/add")
    public String showAddForm(@NonNull Model model)
    {
        model.addAttribute("bookInfo", new BookInfo());
        model.addAttribute("categories", bookCategoryRepository.findAll());
        model.addAttribute("languages", languageRepository.findAll());
        model.addAttribute("authors", authorRepository.findAll());
        return "add-book";
    }

    @PostMapping("/books/add")
    public String addBook(@ModelAttribute BookInfo bookInfo,
                          @RequestParam(required = false) List<Integer> authorIds,
                          @RequestParam(required = false) String authorInput,
                          @RequestParam(required = false) List<Integer> categoryIds,
                          @RequestParam(required = false) String categoriesInput,
                          @RequestParam(required = false) Integer languageId,
                          @RequestParam(required = false) String newLanguageName,
                          @RequestParam(defaultValue = "1") int copies)
    {
        Set<Author> finalAuthors = new HashSet<>();
        if (authorIds != null && !authorIds.isEmpty()) {
            finalAuthors.addAll(authorRepository.findAllById(authorIds));
        }

        if (authorInput != null && !authorInput.isBlank()) {
            String[] newNames = authorInput.split(",");
            for (String name : newNames) {
                if (!name.isBlank()) {
                    finalAuthors.add(getOrCreateAuthor(name));
                }
            }
        }
        bookInfo.setAuthors(finalAuthors);

        Set<BookCategory> finalCategories = new HashSet<>();
        if (categoryIds != null && !categoryIds.isEmpty()) {
            finalCategories.addAll(bookCategoryRepository.findAllById(categoryIds));
        }

        if (categoriesInput != null && !categoriesInput.isBlank()) {
            String[] newCats = categoriesInput.split(",");
            for (String cat : newCats) {
                if (!cat.isBlank()) {
                    finalCategories.add(getOrCreateCategory(cat));
                }
            }
        }
        bookInfo.setCategories(finalCategories);

        Language finalLanguage = null;
        if (newLanguageName != null && !newLanguageName.isBlank()) {
            finalLanguage = languageRepository.findByName(newLanguageName)
                    .orElseGet(() -> languageRepository.save(new Language(newLanguageName)));
        } else if (languageId != null) {
            finalLanguage = languageRepository.findById(languageId).orElse(null);
        }
        bookInfo.setLanguage(finalLanguage);

        BookInfo savedInfo = bookInfoRepository.save(bookInfo);
        createCopies(savedInfo, copies);

        return "redirect:/books";
    }

    @GetMapping("/books/add-copies")
    public String showAddCopiesForm(@RequestParam(required = false) Integer bookInfoId, @NonNull Model model) {
        if (bookInfoId != null) {
            // Pre-select the book if we came from the list view
            BookInfo info = bookInfoRepository.findById(bookInfoId).orElse(null);
            model.addAttribute("selectedBook", info);
        }
        model.addAttribute("bookInfos", bookInfoRepository.findAll());
        return "add-copies";
    }

    @PostMapping("/books/add-copies")
    public String addCopies(@RequestParam Integer bookInfoId, @RequestParam int copies) {
        BookInfo bookInfo = bookInfoRepository.findById(bookInfoId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid BookInfo Id: " + bookInfoId));

        createCopies(bookInfo, copies);
        return "redirect:/books";
    }

    private Author getOrCreateAuthor(String fullName) {
        fullName = fullName.trim();
        String firstName = "";
        String lastName = fullName;

        int lastSpaceIndex = fullName.lastIndexOf(" ");
        final String name = fullName.substring(0, lastSpaceIndex).trim();
        final String surname = fullName.substring(lastSpaceIndex + 1).trim();

        Optional<Author> existing = authorRepository.findByFirstNameAndLastName(firstName, lastName);
        return existing.orElseGet(() -> authorRepository.save(new Author(name, surname)));
    }

    private BookCategory getOrCreateCategory(String name) {
        return bookCategoryRepository.findByName(name)
                .orElseGet(() -> bookCategoryRepository.save(new BookCategory(name)));
    }

    private void createCopies(BookInfo bookInfo, int count) {
        for (int i = 0; i < count; i++) {
            bookRepository.save(new Book(bookInfo));
        }
    }
}
