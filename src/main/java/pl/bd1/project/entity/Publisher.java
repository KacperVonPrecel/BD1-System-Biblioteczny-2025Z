package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@Table(name = "publishers")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class Publisher
{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "publisher_id")
    @SequenceGenerator(allocationSize = 1)
    private Integer id;

    @NonNull
    @Column(name = "name", nullable = false)
    private String name;

    @NonNull
    @Column(name = "email", nullable = false)
    private String email;

    @Nullable
    @Column(name = "telephone")
    private String telephone;

    @NonNull
    @ManyToOne
    @JoinColumn(
            name = "addresses_address_id", nullable = false
    )
    private Address address;
}
