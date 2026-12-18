// [Disponibilitate] [Cererile mele] endpointurile /api/staff-constraints: CRUD, approve / reject
package HospitalStaffScheduling.controller;

import HospitalStaffScheduling.model.StaffConstraint;
import HospitalStaffScheduling.service.StaffConstraintService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/staff-constraints")
public class StaffConstraintController {

    private final StaffConstraintService staffConstraintService;

    public StaffConstraintController(StaffConstraintService staffConstraintService) {
        this.staffConstraintService = staffConstraintService;
    }

    @GetMapping
    public List<StaffConstraint> getAll() {
        return staffConstraintService.findAll();
    }

    @GetMapping("/{id}")
    public StaffConstraint getById(@PathVariable Long id) {
        return staffConstraintService.findById(id);
    }

    // Angajatul trimite cererea (eventual completata de AI); porneste mereu ca PENDING
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffConstraint create(@RequestBody StaffConstraint constraint) {
        return staffConstraintService.create(constraint);
    }

    @PutMapping("/{id}")
    public StaffConstraint update(@PathVariable Long id, @RequestBody StaffConstraint constraint) {
        return staffConstraintService.update(id, constraint);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        staffConstraintService.delete(id);
    }

    // Actiunile managerului: fara body, doar id-ul din adresa
    @PutMapping("/{id}/approve")
    public StaffConstraint approve(@PathVariable Long id) {
        return staffConstraintService.approve(id);
    }

    @PutMapping("/{id}/reject")
    public StaffConstraint reject(@PathVariable Long id) {
        return staffConstraintService.reject(id);
    }
}
