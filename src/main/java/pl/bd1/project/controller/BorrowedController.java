package pl.bd1.project.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.bd1.project.entity.BorrowedBook;
import pl.bd1.project.repository.BorrowedBookRepository;
import org.springframework.ui.Model;

import java.util.List;

@Controller
public class BorrowedController {

    private final @NonNull BorrowedBookRepository borrowedRepository;
    private final JdbcTemplate jdbcTemplate;

    BorrowedController(@NonNull BorrowedBookRepository borrowedBookRepository, JdbcTemplate jdbcTemplate){
        this.borrowedRepository = borrowedBookRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/borrowed-books")
    public String borrowedBooks(@RequestParam Integer readerId, Model model) {

        List<BorrowedBook> borrowedBooks =
                borrowedRepository.findByReaderId(readerId);

        model.addAttribute("borrowedBooks", borrowedBooks);
        return "borrowed-books";
    }

    @PostMapping("/borrowed-books/extend")
    @Transactional
    public String extendBorrow(@RequestParam Integer borrowedId, @RequestParam Integer readerId) {
        jdbcTemplate.execute("BEGIN extend_borrowed_book(?); END;",
                (PreparedStatementCallback<Object>) ps -> {
                    ps.setInt(1, borrowedId);
                    ps.execute();
                    return null;
                });
        return "redirect:/borrowed-books?readerId=" + readerId;
    }


    @PostMapping("/borrowed-books/return")
    @Transactional
    public String returnBorrow(@RequestParam Integer borrowedId, @RequestParam Integer readerId) {
        jdbcTemplate.execute("BEGIN return_borrowed_book(?); END;",
                (PreparedStatementCallback<Object>) ps -> {
                    ps.setInt(1, borrowedId);
                    ps.execute();
                    return null;
                });
        return "redirect:/borrowed-books?readerId=" + readerId;
    }

}
