// [Ture și necesar] tabelul coverage_requirement: necesarul de oameni pe tura
package HospitalStaffScheduling.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

// Cati oameni trebuie pe o tura, de ex: Cardiologie, tura NOAPTE, 1 medic.
// Algoritmul de planificare citeste tabela asta ca sa stie ce locuri are de completat.
@Entity
@Getter
@Setter
public class CoverageRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne
    @JoinColumn(name = "shift_type_id", nullable = false)
    private ShiftType shiftType;

    // Medicii si asistentele se numara separat: o asistenta nu poate inlocui un medic
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Minim 1 (altfel nu ar mai fi o cerinta), maxim 20 ca limita rezonabila pe o sectie
    @Min(1)
    @Max(20)
    @Column(nullable = false)
    private int requiredCount;
}
