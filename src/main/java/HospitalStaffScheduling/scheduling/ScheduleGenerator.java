// [Program] algoritmul greedy care construieste programul (butonul Genereaza)
package HospitalStaffScheduling.scheduling;

import HospitalStaffScheduling.model.CoverageRequirement;
import HospitalStaffScheduling.model.LeaveRequest;
import HospitalStaffScheduling.model.Role;
import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.model.ShiftType;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.model.StaffConstraint;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Algoritmul de planificare (greedy = "lacom": la fiecare pas ia cea mai buna alegere de moment).
//
// Pentru fiecare zi din luna, pentru fiecare tura, pentru fiecare loc liber:
//   1. pastreaza doar angajatii care respecta TOATE regulile (ConstraintChecker)
//   2. dintre ei, alege-l pe cel care a lucrat cel mai putin pana acum (echitate)
//   3. daca nu exista nimeni eligibil, noteaza locul ca neacoperit
//
// Clasa nu lucreaza cu baza de date: primeste datele si intoarce rezultatul.
// Asa poate fi testata usor si salvarea ramane treaba serviciului.
@Component
public class ScheduleGenerator {

    private final ConstraintChecker constraintChecker;

    public ScheduleGenerator(ConstraintChecker constraintChecker) {
        this.constraintChecker = constraintChecker;
    }

    public GenerationResult generate(YearMonth month, List<CoverageRequirement> requirements,
                                     List<Staff> staff, List<LeaveRequest> approvedLeaves,
                                     List<StaffConstraint> staffConstraints) {
        List<ShiftAssignment> allAssignments = new ArrayList<>();
        List<String> uncoveredSlots = new ArrayList<>();

        // Turele fiecarui angajat de pana acum (cheia = id-ul angajatului)
        Map<Long, List<ShiftAssignment>> assignmentsByStaff = new HashMap<>();
        for (Staff person : staff) {
            assignmentsByStaff.put(person.getId(), new ArrayList<>());
        }

        // Completam turele in ordine cronologica: intai ZI (07:00), apoi NOAPTE (19:00)
        List<CoverageRequirement> sortedRequirements = new ArrayList<>(requirements);
        sortedRequirements.sort(Comparator.comparing(r -> r.getShiftType().getStartTime()));

        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);

            for (CoverageRequirement requirement : sortedRequirements) {
                ShiftType shift = requirement.getShiftType();
                Role role = requirement.getRole();
                int filled = 0;

                for (int slot = 0; slot < requirement.getRequiredCount(); slot++) {
                    Staff chosen = pickBestCandidate(staff, role, date, shift, assignmentsByStaff,
                            approvedLeaves, staffConstraints);
                    if (chosen == null) {
                        break; // nimeni eligibil; nici locurile urmatoare nu vor avea pe cineva
                    }
                    ShiftAssignment assignment = new ShiftAssignment();
                    assignment.setStaff(chosen);
                    assignment.setShiftType(shift);
                    assignment.setWorkDate(date);

                    allAssignments.add(assignment);
                    assignmentsByStaff.get(chosen.getId()).add(assignment);
                    filled++;
                }

                if (filled < requirement.getRequiredCount()) {
                    int missing = requirement.getRequiredCount() - filled;
                    uncoveredSlots.add(date + " " + shift.getName() + " " + role + ": lipsesc " + missing);
                }
            }
        }
        return new GenerationResult(allAssignments, uncoveredSlots);
    }

    // Dintre angajatii care au voie sa lucreze, il alege pe cel mai potrivit (sau null daca nu e nimeni)
    private Staff pickBestCandidate(List<Staff> staff, Role role, LocalDate date, ShiftType shift,
                                    Map<Long, List<ShiftAssignment>> assignmentsByStaff,
                                    List<LeaveRequest> approvedLeaves,
                                    List<StaffConstraint> staffConstraints) {
        Staff best = null;
        for (Staff candidate : staff) {
            List<ShiftAssignment> candidateShifts = assignmentsByStaff.get(candidate.getId());
            if (!constraintChecker.canWork(candidate, role, date, shift, candidateShifts,
                    approvedLeaves, staffConstraints)) {
                continue;
            }
            if (best == null || isFairerChoice(candidate, best, shift, assignmentsByStaff)) {
                best = candidate;
            }
        }
        return best;
    }

    // Echitate: cine are mai putine ore luna asta lucreaza primul.
    // La egalitate: cine are mai putine ture de acest tip (ca noptile sa fie impartite corect).
    private boolean isFairerChoice(Staff candidate, Staff currentBest, ShiftType shift,
                                   Map<Long, List<ShiftAssignment>> assignmentsByStaff) {
        List<ShiftAssignment> candidateShifts = assignmentsByStaff.get(candidate.getId());
        List<ShiftAssignment> bestShifts = assignmentsByStaff.get(currentBest.getId());

        long candidateHours = totalHours(candidateShifts);
        long bestHours = totalHours(bestShifts);
        if (candidateHours != bestHours) {
            return candidateHours < bestHours;
        }
        return countShiftsOfType(candidateShifts, shift) < countShiftsOfType(bestShifts, shift);
    }

    private long totalHours(List<ShiftAssignment> shifts) {
        long hours = 0;
        for (ShiftAssignment assignment : shifts) {
            hours += ConstraintChecker.shiftHours(assignment.getShiftType());
        }
        return hours;
    }

    private int countShiftsOfType(List<ShiftAssignment> shifts, ShiftType shift) {
        int count = 0;
        for (ShiftAssignment assignment : shifts) {
            if (assignment.getShiftType().getId().equals(shift.getId())) {
                count++;
            }
        }
        return count;
    }
}
