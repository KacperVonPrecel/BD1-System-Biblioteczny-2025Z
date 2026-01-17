package pl.bd1.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.bd1.project.entity.Address;
import pl.bd1.project.entity.BorrowedBook;

import java.util.List;

public interface BorrowedBookRepository extends JpaRepository<BorrowedBook, Integer> {

    List<BorrowedBook> findByReaderId(Integer readerId);

}
