// [Program] acces la tabelul schedule
package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    // Programul unei sectii pe o anumita luna, daca exista deja (Optional = poate lipsi)
    Optional<Schedule> findByDepartmentIdAndYearAndMonth(Long departmentId, int year, int month);
}
