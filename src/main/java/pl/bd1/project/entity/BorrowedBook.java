package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import pl.bd1.project.BooleanToCharConverter;

import java.time.LocalDate;
import java.util.Date;

@Table(name = "borrowed_books")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class BorrowedBook {
    @NonNull
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(allocationSize = 1)
    @Column(name="borrowed_id", nullable = false)
    private Integer id;

    @NonNull
    @Column(name="date_borrowed", nullable = false)
    private LocalDate dateBorrowed;

    @Column(name="due_date", nullable = false)
    private LocalDate dueDate;

    @Convert(converter = BooleanToCharConverter.class)
    @Column(
            name = "is_due_date_extended",
            nullable = false,
            length = 1,
            columnDefinition = "CHAR(1)"
    )
    private Boolean extended;

    @NonNull
    @ManyToOne
    @JoinColumn(name = "readers_reader_id", nullable = false)
    private Reader reader;

    @NonNull
    @ManyToOne
    @JoinColumn(name = "books_book_id", nullable = false)
    private Book book;
}
