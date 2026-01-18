package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@Table(name = "borrowed_books_history")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class BorrowedHistoryBook {
    @NonNull
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(allocationSize = 1)
    @Column(name="borrowed_history_id", nullable = false)
    private Integer id;

    @NonNull
    @Column(name="date_borrowed", nullable = false)
    private LocalDate dateBorrowed;

    @Column(name="date_returned", nullable = false)
    private LocalDate dateReturned;

    @NonNull
    @ManyToOne
    @JoinColumn(name = "readers_reader_id", nullable = false)
    private Reader reader;

    @NonNull
    @ManyToOne
    @JoinColumn(name = "books_book_id", nullable = false)
    private Book book;

}
