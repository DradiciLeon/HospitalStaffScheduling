// [Secții] logica: CRUD sectii, nume unic, nu stergi o sectie cu angajati
package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.Department;
import HospitalStaffScheduling.repository.DepartmentRepository;
import HospitalStaffScheduling.repository.StaffRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    // Avem nevoie de el doar ca sa verificam daca sectia mai are angajati inainte de stergere
    private final StaffRepository staffRepository;

    // Spring trimite singur repository-urile prin constructor (dependency injection)
    public DepartmentService(DepartmentRepository departmentRepository, StaffRepository staffRepository) {
        this.departmentRepository = departmentRepository;
        this.staffRepository = staffRepository;
    }

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public Department findById(Long id) {
        // 404 in loc de null, ca apelantul sa nu uite sa verifice
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));
    }

    public Department create(Department department) {
        // Ignoram id-ul primit, altfel un POST ar putea suprascrie un departament existent
        department.setId(null);
        checkNameIsFree(department.getName());
        return departmentRepository.save(department);
    }

    public Department update(Long id, Department newData) {
        Department existing = findById(id);
        // Verificam numele doar daca s-a schimbat, altfel s-ar "ciocni" cu el insusi
        if (!existing.getName().equals(newData.getName())) {
            checkNameIsFree(newData.getName());
        }
        existing.setName(newData.getName());
        existing.setMinStaffPerShift(newData.getMinStaffPerShift());
        return departmentRepository.save(existing);
    }

    public void delete(Long id) {
        // Cautam intai, ca sa dam 404 daca nu exista
        Department existing = findById(id);
        // 409 cu mesaj clar, in loc de eroarea 500 data de MySQL (cheia straina department_id)
        if (staffRepository.existsByDepartmentId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Department still has staff");
        }
        departmentRepository.delete(existing);
    }

    private void checkNameIsFree(String name) {
        // 409 cu mesaj clar, in loc de eroarea bazei de date pentru coloana unique
        if (departmentRepository.existsByName(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Department name already exists");
        }
    }
}
