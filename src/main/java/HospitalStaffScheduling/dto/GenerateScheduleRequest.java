// [Program] ce trimite butonul Genereaza: sectia, anul, luna
package HospitalStaffScheduling.dto;

// Ce trimite clientul ca sa genereze un program: sectia si luna.
// Ex. JSON: { "departmentId": 1, "year": 2027, "month": 1 }
public record GenerateScheduleRequest(Long departmentId, int year, int month) {
}
