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
import lombok.Getter;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDate;

// O indisponibilitate a unui angajat, de ex. "Maria Popa nu poate lucra lunea noaptea".
// Poate fi creata de mana sau propusa de AI dintr-o fraza scrisa de manager.
// Ziua se da in UNUL din doua feluri:
//   - dayOfWeek   = se repeta in fiecare saptamana (ex. MONDAY = in fiecare luni)
//   - specificDate = o singura data (ex. 2027-01-24)
@Entity
@Getter
@Setter
public class StaffConstraint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    // DayOfWeek e enum-ul din Java (MONDAY ... SUNDAY); salvat ca text in baza
    @Enumerated(EnumType.STRING)
    private DayOfWeek dayOfWeek;

    private LocalDate specificDate;

    // null = toata ziua (nici ZI, nici NOAPTE)
    @ManyToOne
    @JoinColumn(name = "shift_type_id")
    private ShiftType shiftType;

    // Textul original sau motivul, ca managerul sa stie de unde vine regula
    @Column(length = 500)
    private String description;
}
