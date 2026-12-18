// [Angajați] rolurile: DOCTOR (medic) si NURSE (asistent)
package HospitalStaffScheduling.model;

// Rolurile posibile ale unui angajat.
// Enum in loc de String, ca sa nu apara greseli de scriere ("nurse", "Asistent"...)
public enum Role {
    DOCTOR,
    NURSE
}
