package pl.bd1.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.bd1.project.entity.BookCategory;

import java.util.Optional;

@Repository
public interface BookCategoryRepository extends JpaRepository<BookCategory,Integer> {
    Optional<BookCategory> findByName(String name);
}
