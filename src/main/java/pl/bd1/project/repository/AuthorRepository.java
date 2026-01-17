package pl.bd1.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.bd1.project.entity.Author;

@Repository
public interface AuthorRepository extends JpaRepository<Author,Integer> {
}
