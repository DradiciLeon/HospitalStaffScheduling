// [AI] [Cererile mele] butonul Completeaza automat (AI): fraza -> propunere de cerere
package HospitalStaffScheduling.ai;

import HospitalStaffScheduling.model.ShiftType;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.model.StaffConstraint;
import HospitalStaffScheduling.repository.ShiftTypeRepository;
import HospitalStaffScheduling.repository.StaffRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Transforma o fraza scrisa de manager intr-o constrangere (StaffConstraint) PROPUSA.
// Ex: "Maria Popa nu poate lucra lunea noaptea" -> Maria Popa, MONDAY, NOAPTE.
// Constrangerea NU se salveaza aici: managerul o verifica si o salveaza el (POST /api/staff-constraints).
@Service
public class ConstraintParser {

    // Valori speciale pe care AI-ul le poate alege cand nu gaseste informatia in fraza
    private static final String UNKNOWN = "NECUNOSCUT";
    private static final String NONE = "NICIUNA";
    private static final String ALL_DAY = "TOATA_ZIUA";

    private final OllamaClient ollamaClient;
    private final StaffRepository staffRepository;
    private final ShiftTypeRepository shiftTypeRepository;
    // Citeste textul JSON primit de la AI (biblioteca Jackson, inclusa deja in Spring)
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public ConstraintParser(OllamaClient ollamaClient,
                            StaffRepository staffRepository, ShiftTypeRepository shiftTypeRepository) {
        this.ollamaClient = ollamaClient;
        this.staffRepository = staffRepository;
        this.shiftTypeRepository = shiftTypeRepository;
    }

    // authorId: cand fraza e scrisa chiar de angajat ("Nu pot lucra lunea noaptea"), stim deja
    // despre cine e vorba; cand e null, numele trebuie sa apara in fraza.
    public StaffConstraint parse(String text, Long authorId) {
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Text is required");
        }
        Staff author = null;
        List<Staff> candidates = staffRepository.findAll();
        if (authorId != null) {
            author = staffRepository.findById(authorId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff not found"));
            candidates = List.of(author);
        }
        List<ShiftType> shiftTypes = shiftTypeRepository.findAll();

        String answer = ollamaClient.chat(buildInstructions(author), text, buildJsonSchema(candidates, shiftTypes));
        Map<?, ?> data = jsonMapper.readValue(answer, Map.class);

        // AI-ul doar a citit fraza; verificarea si potrivirea cu baza de date o face codul nostru
        StaffConstraint constraint = new StaffConstraint();
        // Daca stim autorul, nu ne bazam pe AI pentru nume
        constraint.setStaff(author != null ? author : findStaff(candidates, (String) data.get("staffName")));
        constraint.setShiftType(findShiftType(shiftTypes, (String) data.get("shift")));
        constraint.setDescription(text);

        String date = (String) data.get("date");
        String dayOfWeek = (String) data.get("dayOfWeek");

        // Nu lasam AI-ul sa aleaga singur intre "zi a saptamanii" si "data anume":
        // un model mic poate inventa o data. Regula noastra: o data anume se scrie mereu
        // cu cifre ("24 ianuarie"), deci daca fraza nu are cifre, folosim ziua saptamanii.
        boolean textHasDigits = text.chars().anyMatch(Character::isDigit);

        if (textHasDigits && date != null && !NONE.equals(date)) {
            constraint.setSpecificDate(parseDate(date));
        } else if (dayOfWeek != null && !NONE.equals(dayOfWeek)) {
            constraint.setDayOfWeek(DayOfWeek.valueOf(dayOfWeek));
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Could not understand the day. Write a weekday (e.g. 'lunea') or a date (e.g. '24 ianuarie').");
        }
        return constraint;
    }

    // Instructiunile pentru AI: ce inseamna fiecare camp si cum traduce zilele din romana
    private String buildInstructions(Staff author) {
        String whoWrote = author != null
                ? "Fraza este scrisa chiar de angajatul " + author.getName() + " despre el insusi ('nu pot' = el nu poate).\n"
                : "";
        return "Transformi o fraza scrisa intr-un spital intr-o constrangere de program.\n"
                + whoWrote
                + "Data de azi: " + LocalDate.now() + ".\n"
                + "Campuri:\n"
                + "- staffName: numele angajatului, ales EXACT din lista permisa; " + UNKNOWN + " daca nu e clar.\n"
                + "- dayOfWeek: daca fraza contine o zi a saptamanii, o traduci: luni/lunea=MONDAY, marti/martea=TUESDAY, "
                + "miercuri/miercurea=WEDNESDAY, joi/joia=THURSDAY, vineri/vinerea=FRIDAY, sambata=SATURDAY, "
                + "duminica=SUNDAY. " + NONE + " doar daca nu apare nicio zi a saptamanii.\n"
                + "- shift: tura din fraza (noaptea=NOAPTE, ziua=ZI); " + ALL_DAY + " daca nu se spune tura.\n"
                + "- date: DOAR daca fraza contine o data scrisa cu cifre (ex. 24 ianuarie), in format YYYY-MM-DD, "
                + "cea mai apropiata data din viitor. Altfel " + NONE + ". Nu inventa date.\n"
                + "Exemple:\n"
                + "'Ion Pop nu poate lucra martea ziua' -> staffName: Ion Pop, dayOfWeek: TUESDAY, shift: ZI, date: " + NONE + "\n"
                + "'Ion Pop nu poate veni pe 24 ianuarie' -> staffName: Ion Pop, dayOfWeek: " + NONE + ", shift: "
                + ALL_DAY + ", date: data de 24 ianuarie\n"
                + "Raspunzi doar cu JSON.";
    }

    // Schema JSON: AI-ul poate alege DOAR din valorile permise (nume reale, zile, ture reale)
    private Map<String, Object> buildJsonSchema(List<Staff> allStaff, List<ShiftType> shiftTypes) {
        List<String> staffNames = new ArrayList<>();
        for (Staff staff : allStaff) {
            staffNames.add(staff.getName());
        }
        staffNames.add(UNKNOWN);

        List<String> days = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            days.add(day.name());
        }
        days.add(NONE);

        List<String> shifts = new ArrayList<>();
        for (ShiftType shiftType : shiftTypes) {
            shifts.add(shiftType.getName());
        }
        shifts.add(ALL_DAY);

        // LinkedHashMap pastreaza ordinea campurilor; AI-ul le completeaza in aceasta ordine
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("staffName", Map.of("type", "string", "enum", staffNames));
        properties.put("dayOfWeek", Map.of("type", "string", "enum", days));
        properties.put("shift", Map.of("type", "string", "enum", shifts));
        properties.put("date", Map.of("type", "string"));

        return Map.of(
                "type", "object",
                "properties", properties,
                "required", List.of("staffName", "dayOfWeek", "shift", "date"));
    }

    private Staff findStaff(List<Staff> allStaff, String name) {
        for (Staff staff : allStaff) {
            if (staff.getName().equals(name)) {
                return staff;
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Could not identify the staff member. Please write the full name.");
    }

    // TOATA_ZIUA -> null (constrangerea e pentru toata ziua)
    private ShiftType findShiftType(List<ShiftType> shiftTypes, String name) {
        for (ShiftType shiftType : shiftTypes) {
            if (shiftType.getName().equals(name)) {
                return shiftType;
            }
        }
        return null;
    }

    private LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not understand the date: " + date);
        }
    }
}
