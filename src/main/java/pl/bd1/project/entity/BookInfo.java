package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Set;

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

    @Column(name="published_date")
    private LocalDate publishedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "languages_language_id")
    private Language language;

    @ManyToMany(mappedBy = "booksWritten")
    private Set<Author> authors;

    @ManyToMany(mappedBy = "booksCategorized")
    private Set<BookCategory> categories;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publishers_publisher_id")
    private Publisher publisher;
}
