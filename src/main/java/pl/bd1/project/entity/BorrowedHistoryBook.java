package pl.bd1.project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Date;

@Table(name = "borrowed_books_history")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class BorrowedHistoryBook {
    @NonNull
    @Id
    @Column(name="borrowed_history_id", nullable = false)
    private Integer id;

    @NonNull
    @Column(name="date-borrowed", nullable = false)
    private Date dateBorrowed;

    @Column(name="date-returned", nullable = false)
    private Date dateReturned;

}
