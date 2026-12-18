// [Concedii] [Cererile mele] endpointurile /api/leave-requests: CRUD, approve / reject
package HospitalStaffScheduling.controller;

import HospitalStaffScheduling.model.LeaveRequest;
import HospitalStaffScheduling.service.LeaveRequestService;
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

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    public LeaveRequestController(LeaveRequestService leaveRequestService) {
        this.leaveRequestService = leaveRequestService;
    }

    @GetMapping
    public List<LeaveRequest> getAll() {
        return leaveRequestService.findAll();
    }

    @GetMapping("/{id}")
    public LeaveRequest getById(@PathVariable Long id) {
        return leaveRequestService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequest create(@Valid @RequestBody LeaveRequest leaveRequest) {
        return leaveRequestService.create(leaveRequest);
    }

    @PutMapping("/{id}")
    public LeaveRequest update(@PathVariable Long id, @Valid @RequestBody LeaveRequest leaveRequest) {
        return leaveRequestService.update(id, leaveRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        leaveRequestService.delete(id);
    }

    // Actiunile managerului: fara body, doar id-ul din adresa
    @PutMapping("/{id}/approve")
    public LeaveRequest approve(@PathVariable Long id) {
        return leaveRequestService.approve(id);
    }

    @PutMapping("/{id}/reject")
    public LeaveRequest reject(@PathVariable Long id) {
        return leaveRequestService.reject(id);
    }
}
