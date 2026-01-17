package pl.bd1.project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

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
    @Column(name="borrowed_id", nullable = false)
    private Integer id;

    @NonNull
    @Column(name="date-borrowed", nullable = false)
    private Date dateBorrowed;

    @Column(name="due-date", nullable = false)
    private Date dueDate;

    @Column(name="is_due_extended",nullable = false)
    private boolean extended;
}
