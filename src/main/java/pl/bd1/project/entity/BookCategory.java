package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Table(name = "book_categories")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class BookCategory
{

    @Id
    @Column(name = "category_id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(allocationSize = 1)
    private Integer categoryId;

    @NonNull
    @Column(name = "name")
    private String name;

    @ManyToMany
    @JoinTable(
            name = "fk_books_bookcategories",
            joinColumns = @JoinColumn(name = "book_categories_category_id"),
            inverseJoinColumns = @JoinColumn(name = "books_info_isbn")
    )
    private Set<BookInfo> booksCategorized;

}
