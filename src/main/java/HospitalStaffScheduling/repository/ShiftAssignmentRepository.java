// [Program] [Programul secției] [Turele mele] acces la tabelul shift_assignment (doua @Query proprii)
package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.ScheduleStatus;
import HospitalStaffScheduling.model.ShiftAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShiftAssignmentRepository extends JpaRepository<ShiftAssignment, Long> {

    // CUSTOM QUERY: toate turele unui program, ordonate ca intr-un calendar:
    // pe zile, apoi tura de zi inaintea celei de noapte, apoi alfabetic dupa nume
    @Query("SELECT a FROM ShiftAssignment a "
            + "WHERE a.schedule.id = :scheduleId "
            + "ORDER BY a.workDate, a.shiftType.startTime, a.staff.name")
    List<ShiftAssignment> findBySchedule(@Param("scheduleId") Long scheduleId);

    // CUSTOM QUERY: turele unui angajat din programele cu un anumit status (ex. PUBLISHED),
    // ordonate dupa data
    @Query("SELECT a FROM ShiftAssignment a "
            + "WHERE a.staff.id = :staffId "
            + "AND a.schedule.status = :status "
            + "ORDER BY a.workDate")
    List<ShiftAssignment> findShiftsOfStaff(@Param("staffId") Long staffId,
                                            @Param("status") ScheduleStatus status);

    // Turele unui angajat intr-un anumit program (pentru verificarea unei inlocuiri)
    List<ShiftAssignment> findByScheduleIdAndStaffId(Long scheduleId, Long staffId);
}
