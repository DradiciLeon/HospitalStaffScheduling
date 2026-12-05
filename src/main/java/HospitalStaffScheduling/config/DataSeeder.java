package HospitalStaffScheduling.config;

import HospitalStaffScheduling.model.CoverageRequirement;
import HospitalStaffScheduling.model.Department;
import HospitalStaffScheduling.model.LeaveRequest;
import HospitalStaffScheduling.model.LeaveStatus;
import HospitalStaffScheduling.model.Role;
import HospitalStaffScheduling.model.ShiftType;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.repository.CoverageRequirementRepository;
import HospitalStaffScheduling.repository.DepartmentRepository;
import HospitalStaffScheduling.repository.LeaveRequestRepository;
import HospitalStaffScheduling.repository.ShiftTypeRepository;
import HospitalStaffScheduling.repository.StaffRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

// Umple baza cu date realiste la prima pornire, ca aplicatia sa poata fi folosita
// fara sa adaugi nimic de mana (cerinta din proiect).
//
// Cifrele sunt alese ca programul sa poata fi completat:
// o tura are 12 ore, o luna are ~30 de zile cu cate 2 ture pe zi.
// Ex. Cardiologie are nevoie de 2 medici pe zi (1 ZI + 1 NOAPTE) -> 60 de ture de medic pe luna;
// impartite la 5 medici = 12 ture = 144 ore/luna = ~33 ore/saptamana, sub limita de 48.
@Component
public class DataSeeder implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final StaffRepository staffRepository;
    private final ShiftTypeRepository shiftTypeRepository;
    private final CoverageRequirementRepository coverageRequirementRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public DataSeeder(DepartmentRepository departmentRepository,
                      StaffRepository staffRepository,
                      ShiftTypeRepository shiftTypeRepository,
                      CoverageRequirementRepository coverageRequirementRepository,
                      LeaveRequestRepository leaveRequestRepository) {
        this.departmentRepository = departmentRepository;
        this.staffRepository = staffRepository;
        this.shiftTypeRepository = shiftTypeRepository;
        this.coverageRequirementRepository = coverageRequirementRepository;
        this.leaveRequestRepository = leaveRequestRepository;
    }

    @Override
    public void run(String... args) {
        // Rulam doar pe o baza goala, ca sa nu dublam datele la fiecare pornire
        if (departmentRepository.count() > 0) {
            System.out.println("DataSeeder: baza are deja date, nu adaug nimic.");
            return;
        }

        // Turele standard de 12 ore din spitale
        ShiftType day = createShiftType("ZI", LocalTime.of(7, 0), LocalTime.of(19, 0));
        ShiftType night = createShiftType("NOAPTE", LocalTime.of(19, 0), LocalTime.of(7, 0));

        // Cardiologie: ziua 1 medic + 2 asistente, noaptea 1 medic + 1 asistenta
        Department cardiology = createDepartment("Cardiologie", 2);
        createRequirement(cardiology, day, Role.DOCTOR, 1);
        createRequirement(cardiology, day, Role.NURSE, 2);
        createRequirement(cardiology, night, Role.DOCTOR, 1);
        createRequirement(cardiology, night, Role.NURSE, 1);
        List<Staff> cardiologyDoctors = createStaff(cardiology, Role.DOCTOR, 48,
                "Andrei Popescu", "Elena Ionescu", "Mihai Dumitrescu", "Ioana Stan", "Radu Georgescu");
        List<Staff> cardiologyNurses = createStaff(cardiology, Role.NURSE, 40,
                "Maria Popa", "Ana Constantin", "Cristina Marin", "Gabriela Stoica",
                "Diana Matei", "Alina Rusu", "Simona Florea", "Bianca Dinu");

        // ATI (terapie intensiva): pacienti grav bolnavi, deci mai multe asistente pe tura
        Department icu = createDepartment("ATI", 3);
        createRequirement(icu, day, Role.DOCTOR, 1);
        createRequirement(icu, day, Role.NURSE, 3);
        createRequirement(icu, night, Role.DOCTOR, 1);
        createRequirement(icu, night, Role.NURSE, 2);
        List<Staff> icuDoctors = createStaff(icu, Role.DOCTOR, 48,
                "Vlad Munteanu", "Laura Nistor", "Bogdan Tudor", "Irina Lungu", "Sorin Barbu");
        createStaff(icu, Role.NURSE, 40,
                "Roxana Ene", "Daniela Moldovan", "Carmen Toma", "Adriana Serban",
                "Monica Preda", "Larisa Voicu", "Oana Craciun", "Paula Neagu",
                "Teodora Ilie", "Raluca Badea", "Florin Avram", "Cosmin Iordache");

        // Pediatrie: aceleasi cerinte ca la Cardiologie
        Department pediatrics = createDepartment("Pediatrie", 2);
        createRequirement(pediatrics, day, Role.DOCTOR, 1);
        createRequirement(pediatrics, day, Role.NURSE, 2);
        createRequirement(pediatrics, night, Role.DOCTOR, 1);
        createRequirement(pediatrics, night, Role.NURSE, 1);
        createStaff(pediatrics, Role.DOCTOR, 48,
                "Alexandra Cristea", "Dan Manole", "Corina Lazar", "Victor Pavel", "Silvia Oprea");
        createStaff(pediatrics, Role.NURSE, 40,
                "Andreea Sandu", "Mirela Ciobanu", "Lavinia Rotaru", "Denisa Zamfir",
                "Camelia Grigore", "Iulia Petcu", "Sabina Albu", "Ionut Dragomir");

        // Cateva concedii in luna urmatoare, ca algoritmul sa aiba ce respecta
        YearMonth nextMonth = YearMonth.now().plusMonths(1);
        createLeave(cardiologyNurses.get(0), nextMonth, 5, 9, "Concediu de odihna", LeaveStatus.APPROVED);
        createLeave(cardiologyDoctors.get(1), nextMonth, 15, 16, "Conferinta medicala", LeaveStatus.APPROVED);
        createLeave(icuDoctors.get(0), nextMonth, 20, 22, "Eveniment familial", LeaveStatus.PENDING);

        System.out.println("DataSeeder: am adaugat 3 sectii, 2 ture, "
                + staffRepository.count() + " angajati si 3 concedii.");
    }

    private ShiftType createShiftType(String name, LocalTime start, LocalTime end) {
        ShiftType shiftType = new ShiftType();
        shiftType.setName(name);
        shiftType.setStartTime(start);
        shiftType.setEndTime(end);
        return shiftTypeRepository.save(shiftType);
    }

    private Department createDepartment(String name, int minStaffPerShift) {
        Department department = new Department();
        department.setName(name);
        department.setMinStaffPerShift(minStaffPerShift);
        return departmentRepository.save(department);
    }

    private void createRequirement(Department department, ShiftType shiftType, Role role, int count) {
        CoverageRequirement requirement = new CoverageRequirement();
        requirement.setDepartment(department);
        requirement.setShiftType(shiftType);
        requirement.setRole(role);
        requirement.setRequiredCount(count);
        coverageRequirementRepository.save(requirement);
    }

    // "String... names" = poti da oricate nume, separate prin virgula
    private List<Staff> createStaff(Department department, Role role, int maxHoursPerWeek, String... names) {
        List<Staff> created = new ArrayList<>();
        for (String name : names) {
            Staff staff = new Staff();
            staff.setName(name);
            staff.setRole(role);
            staff.setMaxHoursPerWeek(maxHoursPerWeek);
            staff.setDepartment(department);
            created.add(staffRepository.save(staff));
        }
        return created;
    }

    private void createLeave(Staff staff, YearMonth month, int fromDay, int toDay, String reason, LeaveStatus status) {
        LeaveRequest leave = new LeaveRequest();
        leave.setStaff(staff);
        leave.setStartDate(month.atDay(fromDay));
        leave.setEndDate(month.atDay(toDay));
        leave.setReason(reason);
        leave.setStatus(status);
        leaveRequestRepository.save(leave);
    }
}
