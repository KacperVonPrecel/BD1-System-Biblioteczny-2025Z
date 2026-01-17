package pl.bd1.project.entity;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDate;

@Table(name = "books_info")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class BookInfo
{
    @NonNull
    @Id
    @Column(name="ISBN", nullable = false)
    private String ISBN;

    @NonNull
    @Column(name="title", nullable = false)
    private String title;

    @Column(name="published_date", nullable = true)
    private LocalDate publishedDate;
}
