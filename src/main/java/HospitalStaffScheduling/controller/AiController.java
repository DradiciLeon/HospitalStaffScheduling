// [AI] [Program] [Cererile mele] endpointurile /api/ai: parse-constraint (completare cu AI) si schedules/{id}/ask (chatul)
package HospitalStaffScheduling.controller;

import HospitalStaffScheduling.ai.ConstraintParser;
import HospitalStaffScheduling.ai.ScheduleExplainer;
import HospitalStaffScheduling.dto.AiAnswer;
import HospitalStaffScheduling.dto.AskRequest;
import HospitalStaffScheduling.dto.ParseConstraintRequest;
import HospitalStaffScheduling.model.StaffConstraint;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final ConstraintParser constraintParser;
    private final ScheduleExplainer scheduleExplainer;

    public AiController(ConstraintParser constraintParser, ScheduleExplainer scheduleExplainer) {
        this.constraintParser = constraintParser;
        this.scheduleExplainer = scheduleExplainer;
    }

    // AI-ul PROPUNE o constrangere din text; nu se salveaza nimic.
    // Daca managerul e de acord, trimite rezultatul la POST /api/staff-constraints.
    @PostMapping("/parse-constraint")
    public StaffConstraint parseConstraint(@RequestBody ParseConstraintRequest request) {
        return constraintParser.parse(request.text(), request.staffId());
    }

    // Intrebare libera despre un program generat
    @PostMapping("/schedules/{id}/ask")
    public AiAnswer ask(@PathVariable Long id, @RequestBody AskRequest request) {
        return new AiAnswer(scheduleExplainer.answer(id, request.question()));
    }
}
