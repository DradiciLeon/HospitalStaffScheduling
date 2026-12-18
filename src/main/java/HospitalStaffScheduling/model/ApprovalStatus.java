// [Disponibilitate] starile unei cereri de disponibilitate: PENDING, APPROVED, REJECTED
package HospitalStaffScheduling.model;

// Starile unei cereri de disponibilitate trimise de un angajat:
// orice cerere noua e PENDING, apoi managerul o aproba (APPROVED) sau o respinge (REJECTED).
// Algoritmul de planificare tine cont DOAR de cele APPROVED.
public enum ApprovalStatus {
    PENDING,
    APPROVED,
    REJECTED
}
