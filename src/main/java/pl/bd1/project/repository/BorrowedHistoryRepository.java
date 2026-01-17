package pl.bd1.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.bd1.project.entity.BorrowedBook;
import pl.bd1.project.entity.BorrowedHistoryBook;

import java.util.List;

public interface BorrowedHistoryRepository extends JpaRepository<BorrowedHistoryBook, Integer> {
    List<BorrowedHistoryBook> findByReaderId(Integer readerId);
}
