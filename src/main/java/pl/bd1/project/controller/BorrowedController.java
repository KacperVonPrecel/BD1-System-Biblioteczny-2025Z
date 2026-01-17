package pl.bd1.project.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.bd1.project.entity.BorrowedBook;
import pl.bd1.project.repository.BorrowedBookRepository;
import org.springframework.ui.Model;

import java.util.List;

@Controller
public class BorrowedController {

    private final @NonNull BorrowedBookRepository borrowedRepository;

    BorrowedController(@NonNull BorrowedBookRepository borrowedBookRepository){
        this.borrowedRepository = borrowedBookRepository;
    }

    @GetMapping("/borrowed-books")
    public String borrowedBooks(@RequestParam Integer readerId, Model model) {

        List<BorrowedBook> borrowedBooks =
                borrowedRepository.findByReaderId(readerId);

        model.addAttribute("borrowedBooks", borrowedBooks);
        return "borrowed-books";
    }
}
