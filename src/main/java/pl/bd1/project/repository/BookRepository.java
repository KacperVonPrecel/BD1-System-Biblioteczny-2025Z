package pl.bd1.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.bd1.project.entity.Book;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Integer>
{
    @Query("SELECT b FROM Book b WHERE b.id NOT IN " +
            "(SELECT bb.book.id FROM BorrowedBook bb)")
    List<Book> findAvailableBooks();

    @Query("SELECT b FROM Book b WHERE b.id NOT IN " +
            "(SELECT bb.book.id FROM BorrowedBook bb) AND " +
            "LOWER(b.bookInfo.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Book> findAvailableBooksByTitle(@Param("title") String title);
}
