package pl.bd1.project.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.bd1.project.entity.Book;
import pl.bd1.project.entity.BookInfo;
import pl.bd1.project.repository.BookRepository;

import java.util.List;

@Controller
public class BooksController
{
    private final @NonNull BookRepository bookRepository;
    private final JdbcTemplate jdbcTemplate;

    public BooksController(@NonNull BookRepository bookRepository, JdbcTemplate jdbcTemplate)
    {
        this.bookRepository = bookRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/books/list")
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

    @GetMapping("/available-books")
    public String showAvailableBooks(@RequestParam Integer readerId,
                                     @RequestParam(required = false) String title,
                                     Model model) {
        List<Book> books;
        if (title != null && !title.isEmpty()) {
            books = bookRepository.findAvailableBooksByTitle(title);
        } else {
            books = bookRepository.findAvailableBooks();
        }

        model.addAttribute("books", books);
        model.addAttribute("readerId", readerId);
        return "available-books";
    }

    @PostMapping("/borrow")
    public String borrowBook(@RequestParam Integer bookId,
                             @RequestParam Integer readerId) {

        jdbcTemplate.execute(
                "BEGIN borrow_book(?, ?); END;",
                (PreparedStatementCallback<Object>) ps -> {
                    ps.setInt(1, bookId);
                    ps.setInt(2, readerId);
                    ps.execute();
                    return null;
                }
        );

        return "redirect:/available-books?readerId=" + readerId;
    }
}
