// [Secții] tabelul department: sectiile
package HospitalStaffScheduling.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Department {

    // MySQL genereaza id-ul singur (AUTO_INCREMENT)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unic, ca sa nu avem doua sectii cu acelasi nume
    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;

    // Minim 1: o tura fara niciun om nu are sens intr-un spital
    @Min(1)
    @Column(nullable = false)
    private int minStaffPerShift;
}
