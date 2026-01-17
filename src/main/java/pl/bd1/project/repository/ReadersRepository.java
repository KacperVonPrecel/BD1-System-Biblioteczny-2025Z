package pl.bd1.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.bd1.project.entity.Reader;

public interface ReadersRepository extends JpaRepository<Reader, Integer> {
}
