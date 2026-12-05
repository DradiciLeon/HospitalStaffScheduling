package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.ShiftType;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.model.StaffConstraint;
import HospitalStaffScheduling.repository.StaffConstraintRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StaffConstraintService {

    private final StaffConstraintRepository staffConstraintRepository;
    private final StaffService staffService;
    private final ShiftTypeService shiftTypeService;

    public StaffConstraintService(StaffConstraintRepository staffConstraintRepository,
                                  StaffService staffService,
                                  ShiftTypeService shiftTypeService) {
        this.staffConstraintRepository = staffConstraintRepository;
        this.staffService = staffService;
        this.shiftTypeService = shiftTypeService;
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
        return staffConstraintRepository.save(constraint);
    }

    public StaffConstraint update(Long id, StaffConstraint newData) {
        StaffConstraint existing = findById(id);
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
