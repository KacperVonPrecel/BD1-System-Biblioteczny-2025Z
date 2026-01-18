package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Table(name = "authors")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class Author {

    @Id
    @Column(name = "author_id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(allocationSize = 1)
    private Integer id;

    @NonNull
    @Column(name = "first_name")
    private String firstName;

    @NonNull
    @Column(name = "last_name")
    private String lastName;

    @ManyToMany
    @JoinTable(
            name = "fk_books_authors",
            joinColumns = @JoinColumn(name = "authors_author_id"),
            inverseJoinColumns = @JoinColumn(name = "books_info_isbn")
    )
    private Set<BookInfo> booksWritten;
}
