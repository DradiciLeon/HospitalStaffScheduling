// [AI] [Program] intrebarea din chatul AI
package HospitalStaffScheduling.dto;

// Intrebarea managerului despre un program. Ex: { "question": "Cine lucreaza pe 24 noaptea?" }
public record AskRequest(String question) {
}
