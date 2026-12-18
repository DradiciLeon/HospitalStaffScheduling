// [Concedii] [Cererile mele] logica: cerere noua PENDING, aprobare / respingere + notificare
package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.LeaveRequest;
import HospitalStaffScheduling.model.LeaveStatus;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.repository.LeaveRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final StaffService staffService;
    private final NotificationService notificationService;

    public LeaveRequestService(LeaveRequestRepository leaveRequestRepository,
                               StaffService staffService,
                               NotificationService notificationService) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.staffService = staffService;
        this.notificationService = notificationService;
    }

    public List<LeaveRequest> findAll() {
        return leaveRequestRepository.findAll();
    }

    public LeaveRequest findById(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave request not found"));
    }

    public LeaveRequest create(LeaveRequest leaveRequest) {
        leaveRequest.setId(null);
        leaveRequest.setStaff(loadStaff(leaveRequest.getStaff()));
        checkDates(leaveRequest);
        // Orice cerere noua asteapta decizia managerului, indiferent ce trimite clientul
        leaveRequest.setStatus(LeaveStatus.PENDING);
        return leaveRequestRepository.save(leaveRequest);
    }

    public LeaveRequest update(Long id, LeaveRequest newData) {
        LeaveRequest existing = findById(id);
        // O cerere deja aprobata/respinsa nu se mai modifica; se face una noua
        checkIsPending(existing);
        checkDates(newData);
        existing.setStaff(loadStaff(newData.getStaff()));
        existing.setStartDate(newData.getStartDate());
        existing.setEndDate(newData.getEndDate());
        existing.setReason(newData.getReason());
        return leaveRequestRepository.save(existing);
    }

    public void delete(Long id) {
        LeaveRequest existing = findById(id);
        leaveRequestRepository.delete(existing);
    }

    public LeaveRequest approve(Long id) {
        LeaveRequest leaveRequest = findById(id);
        checkIsPending(leaveRequest);
        leaveRequest.setStatus(LeaveStatus.APPROVED);
        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        // Angajatul afla automat decizia
        notificationService.notify(saved.getStaff(), "Concediul tau din " + saved.getStartDate()
                + " pana in " + saved.getEndDate() + " a fost aprobat.");
        return saved;
    }

    public LeaveRequest reject(Long id) {
        LeaveRequest leaveRequest = findById(id);
        checkIsPending(leaveRequest);
        leaveRequest.setStatus(LeaveStatus.REJECTED);
        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        notificationService.notify(saved.getStaff(), "Concediul tau din " + saved.getStartDate()
                + " pana in " + saved.getEndDate() + " a fost respins.");
        return saved;
    }

    // Data de sfarsit poate fi egala cu cea de inceput (concediu de o zi), dar nu inainte
    private void checkDates(LeaveRequest leaveRequest) {
        if (leaveRequest.getEndDate().isBefore(leaveRequest.getStartDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must not be before start date");
        }
    }

    private void checkIsPending(LeaveRequest leaveRequest) {
        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Leave request was already decided");
        }
    }

    // Clientul trimite doar {"id": 5}; luam angajatul complet din baza (404 daca nu exista)
    private Staff loadStaff(Staff staff) {
        if (staff == null || staff.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Staff id is required");
        }
        return staffService.findById(staff.getId());
    }
}
