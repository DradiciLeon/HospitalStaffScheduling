// [Program] [Turele mele] logica: candidatii pentru inlocuire, replace(), turele publicate ale unui angajat
package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.ApprovalStatus;
import HospitalStaffScheduling.model.LeaveRequest;
import HospitalStaffScheduling.model.LeaveStatus;
import HospitalStaffScheduling.model.Schedule;
import HospitalStaffScheduling.model.ScheduleStatus;
import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.model.StaffConstraint;
import HospitalStaffScheduling.repository.LeaveRequestRepository;
import HospitalStaffScheduling.repository.ShiftAssignmentRepository;
import HospitalStaffScheduling.repository.StaffConstraintRepository;
import HospitalStaffScheduling.repository.StaffRepository;
import HospitalStaffScheduling.scheduling.ConstraintChecker;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

// Turele le atribuie algoritmul (vezi ScheduleService.generate).
// Managerul poate doar INLOCUI o persoana pe o tura, iar inlocuitorul trebuie sa respecte
// aceleasi reguli ca la generare (verificate de acelasi ConstraintChecker).
@Service
public class ShiftAssignmentService {

    private final ShiftAssignmentRepository shiftAssignmentRepository;
    private final ScheduleService scheduleService;
    private final StaffService staffService;
    private final StaffRepository staffRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final StaffConstraintRepository staffConstraintRepository;
    private final ConstraintChecker constraintChecker;
    private final NotificationService notificationService;

    public ShiftAssignmentService(ShiftAssignmentRepository shiftAssignmentRepository,
                                  ScheduleService scheduleService,
                                  StaffService staffService,
                                  StaffRepository staffRepository,
                                  LeaveRequestRepository leaveRequestRepository,
                                  StaffConstraintRepository staffConstraintRepository,
                                  ConstraintChecker constraintChecker,
                                  NotificationService notificationService) {
        this.shiftAssignmentRepository = shiftAssignmentRepository;
        this.scheduleService = scheduleService;
        this.staffService = staffService;
        this.staffRepository = staffRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.staffConstraintRepository = staffConstraintRepository;
        this.constraintChecker = constraintChecker;
        this.notificationService = notificationService;
    }

    public List<ShiftAssignment> findAll() {
        return shiftAssignmentRepository.findAll();
    }

    public ShiftAssignment findById(Long id) {
        return shiftAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift assignment not found"));
    }

    // Toate turele unui program (pentru grila lunara a managerului)
    public List<ShiftAssignment> findBySchedule(Long scheduleId) {
        scheduleService.findById(scheduleId); // 404 daca programul nu exista
        return shiftAssignmentRepository.findBySchedule(scheduleId);
    }

    // "Turele mele": angajatul vede doar programele publicate, nu ciornele
    public List<ShiftAssignment> findPublishedShiftsOfStaff(Long staffId) {
        staffService.findById(staffId); // 404 daca angajatul nu exista
        return shiftAssignmentRepository.findShiftsOfStaff(staffId, ScheduleStatus.PUBLISHED);
    }

    // Cine poate prelua tura? Colegii ACTIVI din aceeasi sectie, cu acelasi rol,
    // pentru care ConstraintChecker spune "da" (concediu, odihna, ore, disponibilitate).
    public List<Staff> findReplacementCandidates(Long assignmentId) {
        ShiftAssignment assignment = findById(assignmentId);
        Schedule schedule = assignment.getSchedule();
        Long departmentId = schedule.getDepartment().getId();
        YearMonth month = YearMonth.of(schedule.getYear(), schedule.getMonth());

        // Le citim o singura data, nu pentru fiecare coleg
        List<LeaveRequest> approvedLeaves = leaveRequestRepository.findLeavesInPeriod(
                departmentId, LeaveStatus.APPROVED, month.atDay(1), month.atEndOfMonth());
        List<StaffConstraint> approvedConstraints = staffConstraintRepository.findByStaffDepartmentIdAndStatus(
                departmentId, ApprovalStatus.APPROVED);

        List<Staff> candidates = new ArrayList<>();
        for (Staff colleague : staffRepository.findByDepartmentIdAndActiveTrue(departmentId)) {
            if (colleague.getId().equals(assignment.getStaff().getId())) {
                continue; // nu se poate inlocui cu el insusi
            }
            List<ShiftAssignment> colleagueShifts =
                    shiftAssignmentRepository.findByScheduleIdAndStaffId(schedule.getId(), colleague.getId());
            boolean canWork = constraintChecker.canWork(colleague, assignment.getStaff().getRole(),
                    assignment.getWorkDate(), assignment.getShiftType(), colleagueShifts,
                    approvedLeaves, approvedConstraints);
            if (canWork) {
                candidates.add(colleague);
            }
        }
        return candidates;
    }

    // Muta tura pe alt angajat. Verificam din nou regulile: clientul ar putea trimite pe oricine.
    @Transactional
    public ShiftAssignment replace(Long assignmentId, Long newStaffId) {
        ShiftAssignment assignment = findById(assignmentId);
        Staff newStaff = staffService.findById(newStaffId);

        boolean allowed = false;
        for (Staff candidate : findReplacementCandidates(assignmentId)) {
            if (candidate.getId().equals(newStaffId)) {
                allowed = true;
            }
        }
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    newStaff.getName() + " cannot take this shift (scheduling rules are not met)");
        }

        Staff oldStaff = assignment.getStaff();
        assignment.setStaff(newStaff);
        ShiftAssignment saved = shiftAssignmentRepository.save(assignment);

        // Doar programele publicate sunt vazute de angajati, deci doar atunci ii anuntam
        if (assignment.getSchedule().getStatus() == ScheduleStatus.PUBLISHED) {
            String shift = assignment.getWorkDate() + ", tura " + assignment.getShiftType().getName();
            notificationService.notify(oldStaff, "Tura ta din " + shift + " a fost preluata de " + newStaff.getName() + ".");
            notificationService.notify(newStaff, "Ai primit o tura noua: " + shift + " (in locul lui/ei " + oldStaff.getName() + ").");
        }
        return saved;
    }
}
