package pl.bd1.project.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Table(name = "addresses")
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Data
public class Address
{
    @Id
    @Column(name = "address_id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(allocationSize = 1)
    private Integer id;

    @NonNull
    @Column(name = "city", nullable = false)
    private String city;

    @NonNull
    @Column(name = "postal_code", nullable = false)
    private String postalCode;

    @NonNull
    @Column(name = "street", nullable = false)
    private String street;
}
