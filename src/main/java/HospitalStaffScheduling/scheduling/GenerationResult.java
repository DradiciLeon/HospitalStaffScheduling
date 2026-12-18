// [Program] rezultatul algoritmului: turele si locurile neacoperite
package HospitalStaffScheduling.scheduling;

import HospitalStaffScheduling.model.ShiftAssignment;

import java.util.List;

// Ce intoarce generatorul: turele atribuite + locurile pe care nu le-a putut acoperi.
// "record" = clasa simpla doar cu date (Java genereaza singur constructorul si getterii).
public record GenerationResult(List<ShiftAssignment> assignments, List<String> uncoveredSlots) {
}
