// [Program] [Programul secției] logica: generate() ruleaza algoritmul, publish() publica si trimite notificari
package HospitalStaffScheduling.service;

import HospitalStaffScheduling.dto.GenerateScheduleRequest;
import HospitalStaffScheduling.dto.GenerateScheduleResponse;
import HospitalStaffScheduling.model.ApprovalStatus;
import HospitalStaffScheduling.model.CoverageRequirement;
import HospitalStaffScheduling.model.Department;
import HospitalStaffScheduling.model.LeaveRequest;
import HospitalStaffScheduling.model.LeaveStatus;
import HospitalStaffScheduling.model.Schedule;
import HospitalStaffScheduling.model.ScheduleStatus;
import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.model.StaffConstraint;
import HospitalStaffScheduling.repository.CoverageRequirementRepository;
import HospitalStaffScheduling.repository.LeaveRequestRepository;
import HospitalStaffScheduling.repository.ScheduleRepository;
import HospitalStaffScheduling.repository.ShiftAssignmentRepository;
import HospitalStaffScheduling.repository.StaffConstraintRepository;
import HospitalStaffScheduling.repository.StaffRepository;
import HospitalStaffScheduling.scheduling.GenerationResult;
import HospitalStaffScheduling.scheduling.ScheduleGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final ShiftAssignmentRepository shiftAssignmentRepository;
    private final StaffRepository staffRepository;
    private final CoverageRequirementRepository coverageRequirementRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final StaffConstraintRepository staffConstraintRepository;
    private final DepartmentService departmentService;
    private final NotificationService notificationService;
    private final ScheduleGenerator scheduleGenerator;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           ShiftAssignmentRepository shiftAssignmentRepository,
                           StaffRepository staffRepository,
                           CoverageRequirementRepository coverageRequirementRepository,
                           LeaveRequestRepository leaveRequestRepository,
                           StaffConstraintRepository staffConstraintRepository,
                           DepartmentService departmentService,
                           NotificationService notificationService,
                           ScheduleGenerator scheduleGenerator) {
        this.scheduleRepository = scheduleRepository;
        this.shiftAssignmentRepository = shiftAssignmentRepository;
        this.staffRepository = staffRepository;
        this.coverageRequirementRepository = coverageRequirementRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.staffConstraintRepository = staffConstraintRepository;
        this.departmentService = departmentService;
        this.notificationService = notificationService;
        this.scheduleGenerator = scheduleGenerator;
    }

    public List<Schedule> findAll() {
        return scheduleRepository.findAll();
    }

    public Schedule findById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Schedule not found"));
    }

    // @Transactional: daca ceva da gres la jumatate, nu ramane in baza un program pe jumatate salvat
    @Transactional
    public GenerateScheduleResponse generate(GenerateScheduleRequest request) {
        if (request.departmentId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department id is required");
        }
        if (request.month() < 1 || request.month() > 12 || request.year() < 2000 || request.year() > 2100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid month or year");
        }
        Department department = departmentService.findById(request.departmentId());
        YearMonth month = YearMonth.of(request.year(), request.month());

        Schedule schedule = prepareDraftSchedule(department, month);

        // Datele de care are nevoie algoritmul, toate pentru sectia aleasa
        // Doar angajatii activi pot primi ture noi
        List<Staff> staff = staffRepository.findByDepartmentIdAndActiveTrue(department.getId());
        List<CoverageRequirement> requirements = coverageRequirementRepository.findByDepartmentId(department.getId());
        List<LeaveRequest> approvedLeaves = leaveRequestRepository.findLeavesInPeriod(
                department.getId(), LeaveStatus.APPROVED, month.atDay(1), month.atEndOfMonth());

        // Doar disponibilitatile APROBATE de manager (ex. "Maria nu poate lucra lunea noaptea");
        // cererile in asteptare sau respinse nu blocheaza nimic
        List<StaffConstraint> staffConstraints = staffConstraintRepository.findByStaffDepartmentIdAndStatus(
                department.getId(), ApprovalStatus.APPROVED);

        GenerationResult result = scheduleGenerator.generate(month, requirements, staff, approvedLeaves, staffConstraints);

        for (ShiftAssignment assignment : result.assignments()) {
            assignment.setSchedule(schedule);
        }
        shiftAssignmentRepository.saveAll(result.assignments());

        return new GenerateScheduleResponse(schedule, result.assignments().size(), result.uncoveredSlots());
    }

    // Publicarea: programul devine vizibil pentru angajati si fiecare primeste o notificare
    @Transactional
    public Schedule publish(Long id) {
        Schedule schedule = findById(id);
        if (schedule.getStatus() == ScheduleStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Schedule is already published");
        }
        schedule.setStatus(ScheduleStatus.PUBLISHED);
        scheduleRepository.save(schedule);

        List<ShiftAssignment> assignments = shiftAssignmentRepository.findBySchedule(id);
        List<Staff> departmentStaff = staffRepository.findByDepartmentIdAndActiveTrue(schedule.getDepartment().getId());
        for (Staff person : departmentStaff) {
            int shiftCount = countShiftsOf(person, assignments);
            notificationService.notify(person, "Programul pe " + schedule.getMonth() + "/" + schedule.getYear()
                    + " la " + schedule.getDepartment().getName() + " a fost publicat. Ai " + shiftCount + " ture.");
        }
        return schedule;
    }

    // Daca exista deja o ciorna pentru luna asta, o refolosim si stergem turele vechi (regenerare).
    // Un program deja publicat nu se mai regenereaza: angajatii si-au facut planuri dupa el.
    private Schedule prepareDraftSchedule(Department department, YearMonth month) {
        Optional<Schedule> existing = scheduleRepository.findByDepartmentIdAndYearAndMonth(
                department.getId(), month.getYear(), month.getMonthValue());

        if (existing.isPresent()) {
            Schedule schedule = existing.get();
            if (schedule.getStatus() == ScheduleStatus.PUBLISHED) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Schedule is already published");
            }
            shiftAssignmentRepository.deleteAll(shiftAssignmentRepository.findBySchedule(schedule.getId()));
            return schedule;
        }

        Schedule schedule = new Schedule();
        schedule.setDepartment(department);
        schedule.setYear(month.getYear());
        schedule.setMonth(month.getMonthValue());
        schedule.setStatus(ScheduleStatus.DRAFT);
        return scheduleRepository.save(schedule);
    }

    private int countShiftsOf(Staff person, List<ShiftAssignment> assignments) {
        int count = 0;
        for (ShiftAssignment assignment : assignments) {
            if (assignment.getStaff().getId().equals(person.getId())) {
                count++;
            }
        }
        return count;
    }
}
