// [Ture și necesar] tabelul shift_type: tipurile de tura (ZI, NOAPTE)
package HospitalStaffScheduling.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

// Un tip de tura din spital, de ex. ZI 07:00-19:00 sau NOAPTE 19:00-07:00
@Entity
@Getter
@Setter
public class ShiftType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unic, ca sa nu avem doua ture "ZI"
    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;

    // LocalTime = doar ora, fara data; in JSON se scrie "07:00"
    @NotNull
    @Column(nullable = false)
    private LocalTime startTime;

    // Poate fi mai mica decat startTime: tura de noapte trece de miezul noptii
    @NotNull
    @Column(nullable = false)
    private LocalTime endTime;
}
