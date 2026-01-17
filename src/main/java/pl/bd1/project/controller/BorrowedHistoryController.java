package pl.bd1.project.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.bd1.project.entity.BorrowedBook;
import pl.bd1.project.entity.BorrowedHistoryBook;
import pl.bd1.project.repository.BorrowedBookRepository;
import org.springframework.ui.Model;
import pl.bd1.project.repository.BorrowedHistoryRepository;

import java.util.List;

@Controller
public class BorrowedHistoryController {

    private final @NonNull BorrowedHistoryRepository borrowedHistoryRepository;

    BorrowedHistoryController(@NonNull BorrowedHistoryRepository borrowedBookRepository){
        this.borrowedHistoryRepository = borrowedBookRepository;
    }

    @GetMapping("/borrowed-history")
    public String borrowedHistory(
            @RequestParam Integer readerId,
            Model model) {

        List<BorrowedHistoryBook> borrowedBooks =
                borrowedHistoryRepository.findByReaderId(readerId);

        model.addAttribute("borrowedBooks", borrowedBooks);
        return "borrowed-history";
    }
}