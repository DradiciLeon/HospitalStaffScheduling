// [Angajați] acces la tabelul staff
package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Spring genereaza singur implementarea (findAll, findById, save, delete...)
public interface StaffRepository extends JpaRepository<Staff, Long> {

    // Folosit ca sa nu stergem o sectie care inca are angajati.
    // Spring intelege din nume: "exista vreun Staff cu department.id = ?"
    boolean existsByDepartmentId(Long departmentId);

    // Toti angajatii unei sectii, inclusiv cei inactivi (pentru istoric)
    List<Staff> findByDepartmentId(Long departmentId);

    // Doar angajatii activi ai unei sectii: din ei alege algoritmul de planificare
    List<Staff> findByDepartmentIdAndActiveTrue(Long departmentId);
}
