// [Program] [Disponibilitate] [Concedii] cele 6 reguli verificate de algoritm (rol, concediu, odihna, ore, disponibilitate)
package HospitalStaffScheduling.scheduling;

import HospitalStaffScheduling.model.LeaveRequest;
import HospitalStaffScheduling.model.Role;
import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.model.ShiftType;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.model.StaffConstraint;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Regulile OBLIGATORII (hard). Raspunde la o singura intrebare:
// "Poate angajatul X sa lucreze tura Y in ziua Z?"
// Fiecare regula e o metoda mica, ca sa poata fi explicata si testata separat.
@Component
public class ConstraintChecker {

    // Legislatia muncii: minim 11 ore de odihna intre doua ture
    public static final long MIN_REST_HOURS = 11;

    public boolean canWork(Staff staff, Role requiredRole, LocalDate date, ShiftType shift,
                           List<ShiftAssignment> staffAssignments, List<LeaveRequest> approvedLeaves,
                           List<StaffConstraint> staffConstraints) {
        return hasRequiredRole(staff, requiredRole)
                && !isOnLeave(staff, date, approvedLeaves)
                && !alreadyWorksThatDay(date, staffAssignments)
                && hasEnoughRest(date, shift, staffAssignments)
                && staysUnderWeeklyHours(staff, date, shift, staffAssignments)
                && !isBlockedByConstraint(staff, date, shift, staffConstraints);
    }

    // Regula 6: respecta indisponibilitatile salvate de manager (ex. "nu poate lucra lunea noaptea")
    public boolean isBlockedByConstraint(Staff staff, LocalDate date, ShiftType shift,
                                         List<StaffConstraint> staffConstraints) {
        for (StaffConstraint constraint : staffConstraints) {
            if (!constraint.getStaff().getId().equals(staff.getId())) {
                continue;
            }
            boolean sameWeekDay = constraint.getDayOfWeek() != null && constraint.getDayOfWeek() == date.getDayOfWeek();
            boolean sameDate = constraint.getSpecificDate() != null && constraint.getSpecificDate().equals(date);
            // Fara tura = toata ziua; altfel doar tura respectiva
            boolean sameShift = constraint.getShiftType() == null
                    || constraint.getShiftType().getId().equals(shift.getId());

            if ((sameWeekDay || sameDate) && sameShift) {
                return true;
            }
        }
        return false;
    }

    // Regula 1: o asistenta nu poate ocupa locul unui medic si invers
    public boolean hasRequiredRole(Staff staff, Role requiredRole) {
        return staff.getRole() == requiredRole;
    }

    // Regula 2: nu lucreaza in zilele de concediu aprobat
    public boolean isOnLeave(Staff staff, LocalDate date, List<LeaveRequest> approvedLeaves) {
        for (LeaveRequest leave : approvedLeaves) {
            boolean sameStaff = leave.getStaff().getId().equals(staff.getId());
            boolean dateInsideLeave = !date.isBefore(leave.getStartDate()) && !date.isAfter(leave.getEndDate());
            if (sameStaff && dateInsideLeave) {
                return true;
            }
        }
        return false;
    }

    // Regula 3: maxim o tura pe zi
    public boolean alreadyWorksThatDay(LocalDate date, List<ShiftAssignment> staffAssignments) {
        for (ShiftAssignment assignment : staffAssignments) {
            if (assignment.getWorkDate().equals(date)) {
                return true;
            }
        }
        return false;
    }

    // Regula 4: minim 11 ore libere intre tura noua si oricare alta tura a lui.
    // Ex: dupa NOAPTE (se termina la 07:00) nu poate intra la ZI (incepe la 07:00) -> 0 ore odihna
    public boolean hasEnoughRest(LocalDate date, ShiftType shift, List<ShiftAssignment> staffAssignments) {
        LocalDateTime newStart = shiftStart(date, shift);
        LocalDateTime newEnd = shiftEnd(date, shift);

        for (ShiftAssignment existing : staffAssignments) {
            LocalDateTime oldStart = shiftStart(existing.getWorkDate(), existing.getShiftType());
            LocalDateTime oldEnd = shiftEnd(existing.getWorkDate(), existing.getShiftType());

            Duration rest;
            if (!newStart.isBefore(oldEnd)) {
                rest = Duration.between(oldEnd, newStart);   // tura noua e DUPA cea veche
            } else if (!newEnd.isAfter(oldStart)) {
                rest = Duration.between(newEnd, oldStart);   // tura noua e INAINTE de cea veche
            } else {
                return false;                                // turele se suprapun
            }

            if (rest.toHours() < MIN_REST_HOURS) {
                return false;
            }
        }
        return true;
    }

    // Regula 5: nu depaseste orele maxime pe saptamana (luni-duminica) ale angajatului
    public boolean staysUnderWeeklyHours(Staff staff, LocalDate date, ShiftType shift,
                                         List<ShiftAssignment> staffAssignments) {
        LocalDate monday = date.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);

        long hoursThisWeek = 0;
        for (ShiftAssignment assignment : staffAssignments) {
            LocalDate day = assignment.getWorkDate();
            if (!day.isBefore(monday) && !day.isAfter(sunday)) {
                hoursThisWeek += shiftHours(assignment.getShiftType());
            }
        }
        return hoursThisWeek + shiftHours(shift) <= staff.getMaxHoursPerWeek();
    }

    // Cand incepe tura, ca data + ora
    public static LocalDateTime shiftStart(LocalDate date, ShiftType shift) {
        return date.atTime(shift.getStartTime());
    }

    // Cand se termina tura. Daca ora de final e "mai mica" decat cea de inceput
    // (ex. 19:00 -> 07:00), tura se termina A DOUA ZI.
    public static LocalDateTime shiftEnd(LocalDate date, ShiftType shift) {
        if (shift.getEndTime().isAfter(shift.getStartTime())) {
            return date.atTime(shift.getEndTime());
        }
        return date.plusDays(1).atTime(shift.getEndTime());
    }

    // Cate ore are o tura (ex. 12 pentru ZI si pentru NOAPTE)
    public static long shiftHours(ShiftType shift) {
        LocalDate anyDay = LocalDate.of(2000, 1, 1);
        return Duration.between(shiftStart(anyDay, shift), shiftEnd(anyDay, shift)).toHours();
    }
}
