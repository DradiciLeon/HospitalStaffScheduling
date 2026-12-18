// [Program] ce primeste site-ul dupa generare: programul, nr. de ture, locurile neacoperite
package HospitalStaffScheduling.dto;

import HospitalStaffScheduling.model.Schedule;

import java.util.List;

// Ce primeste clientul dupa generare: programul creat, cate ture s-au atribuit
// si ce locuri au ramas neacoperite (lista goala = totul acoperit).
public record GenerateScheduleResponse(Schedule schedule, int totalAssignments, List<String> uncoveredSlots) {
}
