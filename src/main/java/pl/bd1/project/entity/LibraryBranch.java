package pl.bd1.project.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Table(name = "library_branches")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class LibraryBranch
{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "branch_id")
    @SequenceGenerator(allocationSize = 1)
    private Integer id;

    @NonNull
    @Column(name = "name", nullable = false)
    private String name;


    @NonNull
    @ManyToOne
    @JoinColumn(
            name = "addresses_address_id", nullable = false
    )
    private Address address;
}
