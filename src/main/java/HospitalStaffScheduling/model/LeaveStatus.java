package HospitalStaffScheduling.model;

// Starile unei cereri de concediu: orice cerere noua e PENDING,
// apoi managerul o aproba (APPROVED) sau o respinge (REJECTED)
public enum LeaveStatus {
    PENDING,
    APPROVED,
    REJECTED
}
