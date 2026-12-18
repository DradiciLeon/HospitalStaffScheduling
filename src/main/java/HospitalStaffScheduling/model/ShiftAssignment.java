// [Program] [Programul secției] [Turele mele] tabelul shift_assignment: o casuta din program (cine, ce zi, ce tura)
package HospitalStaffScheduling.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

// O "casuta" din program: angajatul X lucreaza in ziua Y pe tura Z.
// Le va crea algoritmul de planificare.
@Entity
@Getter
@Setter
public class ShiftAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Programul lunar din care face parte
    @ManyToOne
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @ManyToOne
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @ManyToOne
    @JoinColumn(name = "shift_type_id", nullable = false)
    private ShiftType shiftType;

    // Ziua in care incepe tura (tura de noapte se termina a doua zi dimineata)
    @Column(nullable = false)
    private LocalDate workDate;
}
