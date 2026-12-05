package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.ScheduleStatus;
import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.repository.ShiftAssignmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Turele nu se creeaza de mana: le atribuie algoritmul (vezi ScheduleService.generate)
@Service
public class ShiftAssignmentService {

    private final ShiftAssignmentRepository shiftAssignmentRepository;
    private final ScheduleService scheduleService;
    private final StaffService staffService;

    public ShiftAssignmentService(ShiftAssignmentRepository shiftAssignmentRepository,
                                  ScheduleService scheduleService,
                                  StaffService staffService) {
        this.shiftAssignmentRepository = shiftAssignmentRepository;
        this.scheduleService = scheduleService;
        this.staffService = staffService;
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
}
