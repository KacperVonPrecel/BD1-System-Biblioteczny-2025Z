package pl.bd1.project.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.CallableStatementCallback;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String extendBorrow(@RequestParam Integer borrowedId, @RequestParam Integer readerId, RedirectAttributes redirectAttributes) {
        try {
            jdbcTemplate.execute("{call extend_borrowed_book(?)}", (CallableStatementCallback<Object>) cs -> {
                cs.setInt(1, borrowedId);
                cs.execute();
                System.out.println("CallableStatement executed");
                return null;
            });
            System.out.println("Done extend");
            return "redirect:/borrowed-books?readerId=" + readerId;
        }catch (DataAccessException e) {
            String msg = e.getRootCause() != null ? e.getRootCause().getMessage() : e.getMessage();
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/borrowed-books?readerId=" + readerId;
        }
    }


    @PostMapping("/borrowed-books/return")
    @Transactional
    public String returnBorrow(@RequestParam Integer borrowedId, @RequestParam Integer readerId, RedirectAttributes redirectAttributes) {
        try {
        jdbcTemplate.execute("{call return_book(?)}", (CallableStatementCallback<Object>) cs -> {
            cs.setInt(1, borrowedId);
            cs.execute();
            return null;
        });
        }catch (DataAccessException e) {
            String msg = e.getRootCause() != null ? e.getRootCause().getMessage() : e.getMessage();
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/borrowed-books?readerId=" + readerId;
        }
        return "redirect:/borrowed-books?readerId=" + readerId;
    }

}
