package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.StaffConstraint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StaffConstraintRepository extends JpaRepository<StaffConstraint, Long> {

    // Constrangerile angajatilor unei sectii (staff.department.id), pentru algoritm
    List<StaffConstraint> findByStaffDepartmentId(Long departmentId);
}
