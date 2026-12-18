// [Ture și necesar] acces la tabelul coverage_requirement
package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.CoverageRequirement;
import HospitalStaffScheduling.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoverageRequirementRepository extends JpaRepository<CoverageRequirement, Long> {

    // La creare: exista deja o cerinta pentru aceeasi sectie + tura + rol?
    boolean existsByDepartmentIdAndShiftTypeIdAndRole(Long departmentId, Long shiftTypeId, Role role);

    // La modificare: la fel, dar ignoram cerinta pe care o modificam (IdNot)
    boolean existsByDepartmentIdAndShiftTypeIdAndRoleAndIdNot(Long departmentId, Long shiftTypeId, Role role, Long id);

    // Toate cerintele unei sectii: spun algoritmului ce locuri are de completat
    List<CoverageRequirement> findByDepartmentId(Long departmentId);
}
