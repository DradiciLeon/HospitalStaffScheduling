// [Program] [Programul secției] endpointurile /api/schedules: lista, turele unui program, generate, publish
package HospitalStaffScheduling.controller;

import HospitalStaffScheduling.dto.GenerateScheduleRequest;
import HospitalStaffScheduling.dto.GenerateScheduleResponse;
import HospitalStaffScheduling.model.Schedule;
import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.service.ScheduleService;
import HospitalStaffScheduling.service.ShiftAssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final ShiftAssignmentService shiftAssignmentService;

    public ScheduleController(ScheduleService scheduleService, ShiftAssignmentService shiftAssignmentService) {
        this.scheduleService = scheduleService;
        this.shiftAssignmentService = shiftAssignmentService;
    }

    @GetMapping
    public List<Schedule> getAll() {
        return scheduleService.findAll();
    }

    @GetMapping("/{id}")
    public Schedule getById(@PathVariable Long id) {
        return scheduleService.findById(id);
    }

    // Toate turele unui program, ordonate ca intr-un calendar
    @GetMapping("/{id}/assignments")
    public List<ShiftAssignment> getAssignments(@PathVariable Long id) {
        return shiftAssignmentService.findBySchedule(id);
    }

    // Ruleaza algoritmul si propune (sugereaza) un program ca ciorna (DRAFT)
    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public GenerateScheduleResponse generate(@RequestBody GenerateScheduleRequest request) {
        return scheduleService.generate(request);
    }

    // Managerul aproba ciorna: devine PUBLISHED si angajatii primesc notificari
    @PutMapping("/{id}/publish")
    public Schedule publish(@PathVariable Long id) {
        return scheduleService.publish(id);
    }
}
