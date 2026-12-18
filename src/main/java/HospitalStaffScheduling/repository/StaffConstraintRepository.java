// [Disponibilitate] acces la tabelul staff_constraint
package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.ApprovalStatus;
import HospitalStaffScheduling.model.StaffConstraint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StaffConstraintRepository extends JpaRepository<StaffConstraint, Long> {

    // Constrangerile cu un anumit status ale angajatilor unei sectii (staff.department.id).
    // Algoritmul si AI-ul cer doar APPROVED: cererile in asteptare sau respinse nu conteaza.
    List<StaffConstraint> findByStaffDepartmentIdAndStatus(Long departmentId, ApprovalStatus status);
}
