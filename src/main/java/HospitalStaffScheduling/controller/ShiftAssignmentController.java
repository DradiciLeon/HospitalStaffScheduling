package HospitalStaffScheduling.controller;

import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.service.ShiftAssignmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shift-assignments")
public class ShiftAssignmentController {

    private final ShiftAssignmentService shiftAssignmentService;

    public ShiftAssignmentController(ShiftAssignmentService shiftAssignmentService) {
        this.shiftAssignmentService = shiftAssignmentService;
    }

    @GetMapping
    public List<ShiftAssignment> getAll() {
        return shiftAssignmentService.findAll();
    }

    @GetMapping("/{id}")
    public ShiftAssignment getById(@PathVariable Long id) {
        return shiftAssignmentService.findById(id);
    }
}
