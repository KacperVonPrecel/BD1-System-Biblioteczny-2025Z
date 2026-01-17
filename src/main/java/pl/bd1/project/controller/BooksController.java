package pl.bd1.project.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.bd1.project.entity.Book;
import pl.bd1.project.entity.BookInfo;
import pl.bd1.project.repository.BookRepository;

@Controller
public class BooksController
{
    private final @NonNull BookRepository bookRepository;

    public BooksController(@NonNull BookRepository bookRepository)
    {
        this.bookRepository = bookRepository;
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
        model.addAttribute("book", new BookInfo());
        return "add-book";
    }

    @PostMapping("/books/add")
    public String addBook(@ModelAttribute BookInfo bookInfo,
                          @RequestParam int copies)
    {
        for (int i = 0; i < copies; i++)
        {
            final Book book = new Book(bookInfo);
            bookRepository.save(book);
        }
        return "redirect:/books";
    }
}
