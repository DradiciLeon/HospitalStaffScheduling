// [Secții] acces la tabelul department
package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring genereaza singur implementarea (findAll, findById, save, deleteById...)
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // Folosit de service ca sa refuze doua sectii cu acelasi nume
    boolean existsByName(String name);
}
