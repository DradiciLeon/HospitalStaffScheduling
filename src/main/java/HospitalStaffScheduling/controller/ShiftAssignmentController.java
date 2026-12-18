// [Program] endpointurile /api/shift-assignments: candidates si replace (Inlocuieste tura)
package HospitalStaffScheduling.controller;

import HospitalStaffScheduling.dto.ReplaceShiftRequest;
import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.service.ShiftAssignmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    // Colegii care pot prelua tura, conform regulilor
    @GetMapping("/{id}/candidates")
    public List<Staff> getReplacementCandidates(@PathVariable Long id) {
        return shiftAssignmentService.findReplacementCandidates(id);
    }

    // Managerul muta tura pe alt angajat. Body: { "staffId": 7 }
    @PutMapping("/{id}/replace")
    public ShiftAssignment replace(@PathVariable Long id, @RequestBody ReplaceShiftRequest request) {
        return shiftAssignmentService.replace(id, request.staffId());
    }
}
