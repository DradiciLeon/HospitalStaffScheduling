// [Ture și necesar] acces la tabelul shift_type
package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.ShiftType;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring genereaza singur implementarea (findAll, findById, save, delete...)
public interface ShiftTypeRepository extends JpaRepository<ShiftType, Long> {

    // Folosit de service ca sa refuze doua ture cu acelasi nume
    boolean existsByName(String name);
}
