// [Angajați] [Intrare] [Turele mele] endpointurile /api/staff: CRUD, deactivate / activate, /{id}/shifts
package HospitalStaffScheduling.controller;

import HospitalStaffScheduling.model.ShiftAssignment;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.service.ShiftAssignmentService;
import HospitalStaffScheduling.service.StaffService;
import jakarta.validation.Valid;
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

// Controllerul doar primeste si trimite date; deciziile sunt in StaffService
@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;
    private final ShiftAssignmentService shiftAssignmentService;

    public StaffController(StaffService staffService, ShiftAssignmentService shiftAssignmentService) {
        this.staffService = staffService;
        this.shiftAssignmentService = shiftAssignmentService;
    }

    // "Turele mele": turele unui angajat din programele publicate (folosit si de aplicatia mobila)
    @GetMapping("/{id}/shifts")
    public List<ShiftAssignment> getShifts(@PathVariable Long id) {
        return shiftAssignmentService.findPublishedShiftsOfStaff(id);
    }

    @GetMapping
    public List<Staff> getAll() {
        return staffService.findAll();
    }

    @GetMapping("/{id}")
    public Staff getById(@PathVariable Long id) {
        return staffService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Staff create(@Valid @RequestBody Staff staff) {
        return staffService.create(staff);
    }

    @PutMapping("/{id}")
    public Staff update(@PathVariable Long id, @Valid @RequestBody Staff staff) {
        return staffService.update(id, staff);
    }

    // Pentru angajatii plecati: raman in istoric, dar nu mai primesc ture noi
    @PutMapping("/{id}/deactivate")
    public Staff deactivate(@PathVariable Long id) {
        return staffService.deactivate(id);
    }

    @PutMapping("/{id}/activate")
    public Staff activate(@PathVariable Long id) {
        return staffService.activate(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        staffService.delete(id);
    }
}
