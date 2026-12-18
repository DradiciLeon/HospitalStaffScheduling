// [Concedii] [Cererile mele] tabelul leave_request: concediile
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
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

// O cerere de concediu: angajatul X nu poate lucra intre startDate si endDate (inclusiv)
@Entity
@Getter
@Setter
public class LeaveRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Un angajat poate avea mai multe cereri de concediu
    @ManyToOne
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @NotNull
    @Column(nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(nullable = false)
    private LocalDate endDate;

    // Optional, de ex. "Concediu de odihna"
    private String reason;

    // Il seteaza serverul, nu clientul: orice cerere noua porneste ca PENDING
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeaveStatus status;
}
