// [Disponibilitate] [Cererile mele] logica: cerere noua PENDING, aprobare / respingere + notificare
package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.ApprovalStatus;
import HospitalStaffScheduling.model.ShiftType;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.model.StaffConstraint;
import HospitalStaffScheduling.repository.StaffConstraintRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.util.List;

// Cererile de disponibilitate: acelasi flux ca la concedii
// (angajatul trimite -> PENDING -> managerul aproba/respinge -> notificare)
@Service
public class StaffConstraintService {

    private final StaffConstraintRepository staffConstraintRepository;
    private final StaffService staffService;
    private final ShiftTypeService shiftTypeService;
    private final NotificationService notificationService;

    public StaffConstraintService(StaffConstraintRepository staffConstraintRepository,
                                  StaffService staffService,
                                  ShiftTypeService shiftTypeService,
                                  NotificationService notificationService) {
        this.staffConstraintRepository = staffConstraintRepository;
        this.staffService = staffService;
        this.shiftTypeService = shiftTypeService;
        this.notificationService = notificationService;
    }

    public List<StaffConstraint> findAll() {
        return staffConstraintRepository.findAll();
    }

    public StaffConstraint findById(Long id) {
        return staffConstraintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff constraint not found"));
    }

    public StaffConstraint create(StaffConstraint constraint) {
        constraint.setId(null);
        checkExactlyOneDay(constraint);
        constraint.setStaff(loadStaff(constraint.getStaff()));
        constraint.setShiftType(loadShiftTypeOrNull(constraint.getShiftType()));
        // Orice cerere noua asteapta decizia managerului, indiferent ce trimite clientul
        constraint.setStatus(ApprovalStatus.PENDING);
        return staffConstraintRepository.save(constraint);
    }

    public StaffConstraint update(Long id, StaffConstraint newData) {
        StaffConstraint existing = findById(id);
        // O cerere deja decisa nu se mai modifica; angajatul trimite una noua
        checkIsPending(existing);
        checkExactlyOneDay(newData);
        existing.setStaff(loadStaff(newData.getStaff()));
        existing.setShiftType(loadShiftTypeOrNull(newData.getShiftType()));
        existing.setDayOfWeek(newData.getDayOfWeek());
        existing.setSpecificDate(newData.getSpecificDate());
        existing.setDescription(newData.getDescription());
        return staffConstraintRepository.save(existing);
    }

    public void delete(Long id) {
        StaffConstraint existing = findById(id);
        staffConstraintRepository.delete(existing);
    }

    public StaffConstraint approve(Long id) {
        return decide(id, ApprovalStatus.APPROVED, "aprobata");
    }

    public StaffConstraint reject(Long id) {
        return decide(id, ApprovalStatus.REJECTED, "respinsa");
    }

    // Managerul decide; angajatul afla imediat printr-o notificare (salvata + trimisa live)
    private StaffConstraint decide(Long id, ApprovalStatus status, String word) {
        StaffConstraint constraint = findById(id);
        checkIsPending(constraint);
        constraint.setStatus(status);
        StaffConstraint saved = staffConstraintRepository.save(constraint);
        notificationService.notify(saved.getStaff(),
                "Cererea ta de disponibilitate (" + describe(saved) + ") a fost " + word + ".");
        return saved;
    }

    // Ex: "lunea, tura NOAPTE" sau "2027-01-24, toata ziua"
    private String describe(StaffConstraint constraint) {
        String day = constraint.getSpecificDate() != null
                ? constraint.getSpecificDate().toString()
                : weekDayName(constraint.getDayOfWeek());
        String shift = constraint.getShiftType() != null
                ? "tura " + constraint.getShiftType().getName()
                : "toata ziua";
        return day + ", " + shift;
    }

    private String weekDayName(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "lunea";
            case TUESDAY -> "martea";
            case WEDNESDAY -> "miercurea";
            case THURSDAY -> "joia";
            case FRIDAY -> "vinerea";
            case SATURDAY -> "sambata";
            case SUNDAY -> "duminica";
        };
    }

    private void checkIsPending(StaffConstraint constraint) {
        if (constraint.getStatus() != ApprovalStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Request was already decided");
        }
    }

    // Ziua trebuie data intr-un singur fel: fie "in fiecare luni", fie "pe 24 ianuarie"
    private void checkExactlyOneDay(StaffConstraint constraint) {
        boolean hasDayOfWeek = constraint.getDayOfWeek() != null;
        boolean hasDate = constraint.getSpecificDate() != null;
        if (hasDayOfWeek == hasDate) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Set exactly one of dayOfWeek or specificDate");
        }
    }

    private Staff loadStaff(Staff staff) {
        if (staff == null || staff.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Staff id is required");
        }
        return staffService.findById(staff.getId());
    }

    // Tura e optionala: daca lipseste, constrangerea e pentru toata ziua
    private ShiftType loadShiftTypeOrNull(ShiftType shiftType) {
        if (shiftType == null || shiftType.getId() == null) {
            return null;
        }
        return shiftTypeService.findById(shiftType.getId());
    }
}
