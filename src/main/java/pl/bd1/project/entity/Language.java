package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "languages")
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class Language
{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "language_id", nullable = false)
    private Integer id;

    @NonNull
    @Column(name = "name", unique = true, nullable = false)
    private String name;
}
