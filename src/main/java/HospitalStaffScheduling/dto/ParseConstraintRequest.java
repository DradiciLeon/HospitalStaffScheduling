// [AI] [Cererile mele] ce trimite butonul Completeaza automat (AI): fraza si autorul
package HospitalStaffScheduling.dto;

// Fraza de analizat si, optional, cine a scris-o.
// Ex. angajat: { "text": "Nu pot lucra lunea noaptea", "staffId": 36 }
// Ex. fara autor: { "text": "Maria Popa nu poate lucra lunea noaptea" }
public record ParseConstraintRequest(String text, Long staffId) {
}
