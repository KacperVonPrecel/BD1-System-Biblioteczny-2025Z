package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "book")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class Book
{
    @Id
    @Column(name = "book_id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;

    @NonNull
    @ManyToOne(cascade = CascadeType.PERSIST)
    private BookInfo bookInfo;
}
