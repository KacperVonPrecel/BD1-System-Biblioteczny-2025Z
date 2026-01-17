package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@Table(name = "book_categories")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class BookCategory {

    @Id
    @Column(name = "category_id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer category_id;

    @Column(name = "name")
    private String name;

    @ManyToMany
    @JoinTable(
            name = "fk_books_bookcategories",
            joinColumns = @JoinColumn(name = "book_categories_category_id"),
            inverseJoinColumns = @JoinColumn(name = "books_info_isbn")
    )
    Set<BookInfo> booksCategorized;

}
