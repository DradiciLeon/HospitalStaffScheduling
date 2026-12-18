// [AI] [Program] chatul de sub grila: serverul calculeaza datele, AI-ul formuleaza raspunsul
package HospitalStaffScheduling.ai;

import HospitalStaffScheduling.model.ApprovalStatus;
import HospitalStaffScheduling.model.CoverageRequirement;
import HospitalStaffScheduling.model.LeaveRequest;
import HospitalStaffScheduling.model.LeaveStatus;
import HospitalStaffScheduling.model.Schedule;
import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.model.StaffConstraint;
import HospitalStaffScheduling.repository.CoverageRequirementRepository;
import HospitalStaffScheduling.repository.LeaveRequestRepository;
import HospitalStaffScheduling.repository.ShiftAssignmentRepository;
import HospitalStaffScheduling.repository.StaffConstraintRepository;
import HospitalStaffScheduling.repository.StaffRepository;
import HospitalStaffScheduling.scheduling.ConstraintChecker;
import HospitalStaffScheduling.service.ScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

// Raspunde la intrebari despre un program ("De ce are Andrei atatea nopti?").
// Pasul important: NOI calculam cifrele din baza de date si i le dam AI-ului ca text.
// AI-ul doar le citeste si formuleaza raspunsul, deci nu are de unde sa inventeze date.
@Service
public class ScheduleExplainer {

    private static final String INSTRUCTIONS =
            "Esti asistentul managerului unui spital si raspunzi la intrebari despre programul de ture. "
            + "Raspunzi in limba romana, scurt si clar (maxim 6 propozitii). "
            + "Folosesti DOAR datele primite. Daca raspunsul nu se afla in date, spui ca nu ai aceasta informatie. "
            + "Nu inventa nume, zile sau cifre.";

    private final OllamaClient ollamaClient;
    private final ScheduleService scheduleService;
    private final ShiftAssignmentRepository shiftAssignmentRepository;
    private final StaffRepository staffRepository;
    private final CoverageRequirementRepository coverageRequirementRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final StaffConstraintRepository staffConstraintRepository;

    public ScheduleExplainer(OllamaClient ollamaClient,
                             ScheduleService scheduleService,
                             ShiftAssignmentRepository shiftAssignmentRepository,
                             StaffRepository staffRepository,
                             CoverageRequirementRepository coverageRequirementRepository,
                             LeaveRequestRepository leaveRequestRepository,
                             StaffConstraintRepository staffConstraintRepository) {
        this.ollamaClient = ollamaClient;
        this.scheduleService = scheduleService;
        this.shiftAssignmentRepository = shiftAssignmentRepository;
        this.staffRepository = staffRepository;
        this.coverageRequirementRepository = coverageRequirementRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.staffConstraintRepository = staffConstraintRepository;
    }

    public String answer(Long scheduleId, String question) {
        if (question == null || question.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question is required");
        }
        Schedule schedule = scheduleService.findById(scheduleId);
        String facts = describeSchedule(schedule);
        return ollamaClient.chat(INSTRUCTIONS, "DATE:\n" + facts + "\nINTREBARE: " + question, null);
    }

    // Construieste un rezumat in text al programului, cu cifrele deja calculate
    private String describeSchedule(Schedule schedule) {
        Long departmentId = schedule.getDepartment().getId();
        YearMonth month = YearMonth.of(schedule.getYear(), schedule.getMonth());

        List<ShiftAssignment> assignments = shiftAssignmentRepository.findBySchedule(schedule.getId());
        List<Staff> staff = staffRepository.findByDepartmentId(departmentId);
        List<CoverageRequirement> requirements = coverageRequirementRepository.findByDepartmentId(departmentId);
        List<LeaveRequest> leaves = leaveRequestRepository.findLeavesInPeriod(
                departmentId, LeaveStatus.APPROVED, month.atDay(1), month.atEndOfMonth());
        List<StaffConstraint> constraints = staffConstraintRepository.findByStaffDepartmentIdAndStatus(
                departmentId, ApprovalStatus.APPROVED);

        StringBuilder text = new StringBuilder();
        text.append("Sectia: ").append(schedule.getDepartment().getName())
                .append(". Luna: ").append(schedule.getMonth()).append("/").append(schedule.getYear())
                .append(". Status: ").append(schedule.getStatus()).append(".\n");
        text.append("Reguli: o tura pe zi, minim ").append(ConstraintChecker.MIN_REST_HOURS)
                .append(" ore de odihna intre ture, fara ture in concediu, ore maxime pe saptamana pentru fiecare angajat. ")
                .append("Algoritmul alege pentru fiecare loc angajatul eligibil cu cele mai putine ore.\n");

        text.append("Necesar pe fiecare tura:\n");
        for (CoverageRequirement requirement : requirements) {
            text.append("- ").append(requirement.getShiftType().getName()).append(": ")
                    .append(requirement.getRequiredCount()).append(" ").append(requirement.getRole()).append("\n");
        }

        text.append("Angajati:\n");
        for (Staff person : staff) {
            text.append(describePerson(person, assignments)).append("\n");
        }

        text.append("Concedii aprobate:\n");
        for (LeaveRequest leave : leaves) {
            text.append("- ").append(leave.getStaff().getName()).append(": ")
                    .append(leave.getStartDate()).append(" - ").append(leave.getEndDate()).append("\n");
        }

        text.append("Indisponibilitati aprobate:\n");
        for (StaffConstraint constraint : constraints) {
            text.append("- ").append(constraint.getStaff().getName()).append(": ")
                    .append(constraint.getDescription()).append("\n");
        }

        text.append("Locuri neacoperite:\n").append(describeGaps(month, requirements, assignments));
        return text.toString();
    }

    // Ex: "- Maria Popa (NURSE, max 40 h/sapt): 12 ture (8 ZI, 4 NOAPTE), 144 ore, 3 in weekend. Zile: 1 ZI, 3 NOAPTE, ..."
    private String describePerson(Staff person, List<ShiftAssignment> assignments) {
        int total = 0;
        int nights = 0;
        int weekend = 0;
        long hours = 0;
        StringBuilder days = new StringBuilder();

        for (ShiftAssignment assignment : assignments) {
            if (!assignment.getStaff().getId().equals(person.getId())) {
                continue;
            }
            total++;
            hours += ConstraintChecker.shiftHours(assignment.getShiftType());
            // Tura care incepe seara si se termina a doua zi e tura de noapte
            if (assignment.getShiftType().getEndTime().isBefore(assignment.getShiftType().getStartTime())) {
                nights++;
            }
            DayOfWeek day = assignment.getWorkDate().getDayOfWeek();
            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                weekend++;
            }
            days.append(assignment.getWorkDate().getDayOfMonth()).append(" ")
                    .append(assignment.getShiftType().getName()).append(", ");
        }

        return "- " + person.getName() + " (" + person.getRole() + ", max " + person.getMaxHoursPerWeek()
                + " h/sapt): " + total + " ture (" + (total - nights) + " de zi, " + nights + " de noapte), "
                + hours + " ore, " + weekend + " in weekend. Zile: " + days;
    }

    // Compara, zi cu zi, cati oameni trebuiau cu cati au fost pusi efectiv
    private String describeGaps(YearMonth month, List<CoverageRequirement> requirements,
                                List<ShiftAssignment> assignments) {
        StringBuilder gaps = new StringBuilder();
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            for (CoverageRequirement requirement : requirements) {
                int assigned = 0;
                for (ShiftAssignment assignment : assignments) {
                    boolean sameDay = assignment.getWorkDate().equals(date);
                    boolean sameShift = assignment.getShiftType().getId().equals(requirement.getShiftType().getId());
                    boolean sameRole = assignment.getStaff().getRole() == requirement.getRole();
                    if (sameDay && sameShift && sameRole) {
                        assigned++;
                    }
                }
                if (assigned < requirement.getRequiredCount()) {
                    gaps.append("- ").append(date).append(" ").append(requirement.getShiftType().getName())
                            .append(": lipsesc ").append(requirement.getRequiredCount() - assigned)
                            .append(" ").append(requirement.getRole()).append("\n");
                }
            }
        }
        return gaps.isEmpty() ? "niciunul, toate turele sunt acoperite\n" : gaps.toString();
    }
}
