// [Ture și necesar] endpointurile /api/shift-types (CRUD tipuri de tura)
package HospitalStaffScheduling.controller;

import HospitalStaffScheduling.model.ShiftType;
import HospitalStaffScheduling.service.ShiftTypeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controllerul doar primeste si trimite date; deciziile sunt in ShiftTypeService
@RestController
@RequestMapping("/api/shift-types")
public class ShiftTypeController {

    private final ShiftTypeService shiftTypeService;

    public ShiftTypeController(ShiftTypeService shiftTypeService) {
        this.shiftTypeService = shiftTypeService;
    }

    @GetMapping
    public List<ShiftType> getAll() {
        return shiftTypeService.findAll();
    }

    @GetMapping("/{id}")
    public ShiftType getById(@PathVariable Long id) {
        return shiftTypeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShiftType create(@Valid @RequestBody ShiftType shiftType) {
        return shiftTypeService.create(shiftType);
    }

    @PutMapping("/{id}")
    public ShiftType update(@PathVariable Long id, @Valid @RequestBody ShiftType shiftType) {
        return shiftTypeService.update(id, shiftType);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        shiftTypeService.delete(id);
    }
}
