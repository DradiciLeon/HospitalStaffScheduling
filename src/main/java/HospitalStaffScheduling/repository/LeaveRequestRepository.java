// [Concedii] acces la tabelul leave_request (@Query findLeavesInPeriod)
package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.LeaveRequest;
import HospitalStaffScheduling.model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    // CUSTOM QUERY: concediile cu un anumit status (APPROVED) ale angajatilor unei sectii,
    // care se suprapun macar o zi cu perioada [periodStart, periodEnd].
    // Un concediu se suprapune cu perioada daca incepe inainte de sfarsitul ei
    // si se termina dupa inceputul ei.
    @Query("SELECT l FROM LeaveRequest l "
            + "WHERE l.staff.department.id = :departmentId "
            + "AND l.status = :status "
            + "AND l.startDate <= :periodEnd "
            + "AND l.endDate >= :periodStart")
    List<LeaveRequest> findLeavesInPeriod(@Param("departmentId") Long departmentId,
                                          @Param("status") LeaveStatus status,
                                          @Param("periodStart") LocalDate periodStart,
                                          @Param("periodEnd") LocalDate periodEnd);
}
