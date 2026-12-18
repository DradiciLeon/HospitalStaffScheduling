// [Angajați] tabelul staff: angajatii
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    // STRING salveaza in baza "DOCTOR"/"NURSE", nu 0/1, ca sa fie usor de citit in MySQL
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Maxim 48: limita legala de ore pe saptamana; algoritmul de ture o va respecta
    @Min(1)
    @Max(48)
    @Column(nullable = false)
    private int maxHoursPerWeek;

    // Multi angajati apartin unei singure sectii -> in tabela staff apare coloana department_id
    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    // Un angajat plecat nu se sterge (ar disparea istoricul lui), ci se dezactiveaza:
    // nu mai primeste ture noi si nu se mai poate loga, dar programele vechi raman.
    // "default true": angajatii deja existenti in baza raman activi cand apare coloana.
    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean active = true;
}
