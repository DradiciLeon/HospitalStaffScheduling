// [Ture și necesar] logica: CRUD necesar, fara combinatii duplicate
package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.CoverageRequirement;
import HospitalStaffScheduling.model.Department;
import HospitalStaffScheduling.model.ShiftType;
import HospitalStaffScheduling.repository.CoverageRequirementRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CoverageRequirementService {

    private final CoverageRequirementRepository coverageRequirementRepository;
    private final DepartmentService departmentService;
    private final ShiftTypeService shiftTypeService;

    public CoverageRequirementService(CoverageRequirementRepository coverageRequirementRepository,
                                      DepartmentService departmentService,
                                      ShiftTypeService shiftTypeService) {
        this.coverageRequirementRepository = coverageRequirementRepository;
        this.departmentService = departmentService;
        this.shiftTypeService = shiftTypeService;
    }

    public List<CoverageRequirement> findAll() {
        return coverageRequirementRepository.findAll();
    }

    public CoverageRequirement findById(Long id) {
        return coverageRequirementRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Coverage requirement not found"));
    }

    public CoverageRequirement create(CoverageRequirement requirement) {
        requirement.setId(null);
        requirement.setDepartment(loadDepartment(requirement.getDepartment()));
        requirement.setShiftType(loadShiftType(requirement.getShiftType()));
        // Doua cerinte pentru aceeasi sectie + tura + rol s-ar contrazice (2 medici sau 3?)
        boolean duplicate = coverageRequirementRepository.existsByDepartmentIdAndShiftTypeIdAndRole(
                requirement.getDepartment().getId(), requirement.getShiftType().getId(), requirement.getRole());
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Requirement already exists for this department, shift and role");
        }
        return coverageRequirementRepository.save(requirement);
    }

    public CoverageRequirement update(Long id, CoverageRequirement newData) {
        CoverageRequirement existing = findById(id);
        Department department = loadDepartment(newData.getDepartment());
        ShiftType shiftType = loadShiftType(newData.getShiftType());
        boolean duplicate = coverageRequirementRepository.existsByDepartmentIdAndShiftTypeIdAndRoleAndIdNot(
                department.getId(), shiftType.getId(), newData.getRole(), id);
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Requirement already exists for this department, shift and role");
        }
        existing.setDepartment(department);
        existing.setShiftType(shiftType);
        existing.setRole(newData.getRole());
        existing.setRequiredCount(newData.getRequiredCount());
        return coverageRequirementRepository.save(existing);
    }

    public void delete(Long id) {
        CoverageRequirement existing = findById(id);
        coverageRequirementRepository.delete(existing);
    }

    private Department loadDepartment(Department department) {
        if (department == null || department.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department id is required");
        }
        return departmentService.findById(department.getId());
    }

    private ShiftType loadShiftType(ShiftType shiftType) {
        if (shiftType == null || shiftType.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift type id is required");
        }
        return shiftTypeService.findById(shiftType.getId());
    }
}
