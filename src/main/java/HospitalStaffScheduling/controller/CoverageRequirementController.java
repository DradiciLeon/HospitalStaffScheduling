// [Ture și necesar] endpointurile /api/coverage-requirements (CRUD necesar pe ture)
package HospitalStaffScheduling.controller;

import HospitalStaffScheduling.model.CoverageRequirement;
import HospitalStaffScheduling.service.CoverageRequirementService;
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

@RestController
@RequestMapping("/api/coverage-requirements")
public class CoverageRequirementController {

    private final CoverageRequirementService coverageRequirementService;

    public CoverageRequirementController(CoverageRequirementService coverageRequirementService) {
        this.coverageRequirementService = coverageRequirementService;
    }

    @GetMapping
    public List<CoverageRequirement> getAll() {
        return coverageRequirementService.findAll();
    }

    @GetMapping("/{id}")
    public CoverageRequirement getById(@PathVariable Long id) {
        return coverageRequirementService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CoverageRequirement create(@Valid @RequestBody CoverageRequirement requirement) {
        return coverageRequirementService.create(requirement);
    }

    @PutMapping("/{id}")
    public CoverageRequirement update(@PathVariable Long id, @Valid @RequestBody CoverageRequirement requirement) {
        return coverageRequirementService.update(id, requirement);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        coverageRequirementService.delete(id);
    }
}
