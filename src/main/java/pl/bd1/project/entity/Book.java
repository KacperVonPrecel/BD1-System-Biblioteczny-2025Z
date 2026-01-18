package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "books")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class Book
{
    @Id
    @Column(name = "book_id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(allocationSize = 1)
    private Integer id;

    @NonNull
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(
            name = "books_info_isbn"
    )
    private BookInfo bookInfo;

    @ManyToOne
    @JoinColumn(name = "library_branches_branch_id", nullable = false)
    private LibraryBranch libraryBranch;
}
