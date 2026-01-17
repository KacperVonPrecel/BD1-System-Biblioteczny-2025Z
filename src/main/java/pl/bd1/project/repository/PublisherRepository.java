package pl.bd1.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.bd1.project.entity.Publisher;

@Repository
public interface PublisherRepository extends JpaRepository<Publisher, Integer>
{
}
