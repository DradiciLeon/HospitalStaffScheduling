// [Angajați] logica: CRUD angajati, dezactivare / reactivare
package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.Department;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.repository.StaffRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StaffService {

    private final StaffRepository staffRepository;
    // Folosim DepartmentService (nu repository-ul direct), ca sa refolosim 404-ul lui
    private final DepartmentService departmentService;

    public StaffService(StaffRepository staffRepository, DepartmentService departmentService) {
        this.staffRepository = staffRepository;
        this.departmentService = departmentService;
    }

    public List<Staff> findAll() {
        return staffRepository.findAll();
    }

    public Staff findById(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff not found"));
    }

    public Staff create(Staff staff) {
        // Ignoram id-ul primit, altfel un POST ar putea suprascrie un angajat existent
        staff.setId(null);
        staff.setActive(true);   // un angajat nou e mereu activ
        staff.setDepartment(loadDepartment(staff.getDepartment()));
        return staffRepository.save(staff);
    }

    public Staff update(Long id, Staff newData) {
        Staff existing = findById(id);
        existing.setName(newData.getName());
        existing.setRole(newData.getRole());
        existing.setMaxHoursPerWeek(newData.getMaxHoursPerWeek());
        existing.setDepartment(loadDepartment(newData.getDepartment()));
        return staffRepository.save(existing);
    }

    // Stergerea merge doar pentru cineva fara istoric (ture, concedii...);
    // altfel GlobalExceptionHandler raspunde cu 409. Pentru cei plecati se foloseste deactivate.
    public void delete(Long id) {
        Staff existing = findById(id);
        staffRepository.delete(existing);
    }

    public Staff deactivate(Long id) {
        Staff staff = findById(id);
        staff.setActive(false);
        return staffRepository.save(staff);
    }

    public Staff activate(Long id) {
        Staff staff = findById(id);
        staff.setActive(true);
        return staffRepository.save(staff);
    }

    // Clientul trimite doar {"id": 1}; luam sectia completa din baza (404 daca nu exista)
    private Department loadDepartment(Department department) {
        if (department == null || department.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department id is required");
        }
        return departmentService.findById(department.getId());
    }
}
