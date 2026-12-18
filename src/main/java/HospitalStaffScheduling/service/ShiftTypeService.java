// [Ture și necesar] logica: CRUD tipuri de tura, nume unic
package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.ShiftType;
import HospitalStaffScheduling.repository.ShiftTypeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ShiftTypeService {

    private final ShiftTypeRepository shiftTypeRepository;

    public ShiftTypeService(ShiftTypeRepository shiftTypeRepository) {
        this.shiftTypeRepository = shiftTypeRepository;
    }

    public List<ShiftType> findAll() {
        return shiftTypeRepository.findAll();
    }

    public ShiftType findById(Long id) {
        return shiftTypeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift type not found"));
    }

    public ShiftType create(ShiftType shiftType) {
        // Ignoram id-ul primit, altfel un POST ar putea suprascrie o tura existenta
        shiftType.setId(null);
        checkTimesAreDifferent(shiftType);
        checkNameIsFree(shiftType.getName());
        return shiftTypeRepository.save(shiftType);
    }

    public ShiftType update(Long id, ShiftType newData) {
        ShiftType existing = findById(id);
        checkTimesAreDifferent(newData);
        // Verificam numele doar daca s-a schimbat, altfel s-ar "ciocni" cu el insusi
        if (!existing.getName().equals(newData.getName())) {
            checkNameIsFree(newData.getName());
        }
        existing.setName(newData.getName());
        existing.setStartTime(newData.getStartTime());
        existing.setEndTime(newData.getEndTime());
        return shiftTypeRepository.save(existing);
    }

    public void delete(Long id) {
        ShiftType existing = findById(id);
        shiftTypeRepository.delete(existing);
    }

    // O tura care incepe si se termina la aceeasi ora ar avea 0 ore, deci nu are sens
    private void checkTimesAreDifferent(ShiftType shiftType) {
        if (shiftType.getStartTime().equals(shiftType.getEndTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start time and end time must be different");
        }
    }

    private void checkNameIsFree(String name) {
        // 409 cu mesaj clar, in loc de eroarea bazei de date pentru coloana unique
        if (shiftTypeRepository.existsByName(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Shift type name already exists");
        }
    }
}
