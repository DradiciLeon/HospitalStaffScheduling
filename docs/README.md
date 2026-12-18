# Diagrame – Gardă (AI Hospital Staff Scheduling)

## 1. Diagrama bloc

![Diagrama bloc](diagrama-bloc.png)

Aplicația are trei părți principale:
- **Clienții**: aplicația web (Vue), folosită de manager și de angajați, și aplicația mobilă (Expo), folosită de angajați. Amândouă vorbesc cu serverul prin HTTP/JSON.
- **Serverul Spring Boot** are mai multe straturi:
  - controllerele primesc cererile;
  - serviciile aplică regulile;
  - algoritmul construiește programul;
  - repository-urile citesc și scriu în MySQL.
- **Notificările** pleacă de la servicii și ajung pe loc, prin WebSocket, la web și la telefon.

**Modulul AI** folosește un model local (Ollama, gemma4:e2b) pentru două lucruri: transformă o frază scrisă de om într-o cerere de disponibilitate și răspunde la întrebări despre program. Programul în sine îl decide algoritmul, nu AI-ul.

## 2. Diagrama use-case

![Diagrama use-case](diagrama-use-case.png)

Aplicația are doi actori:
- **Managerul** construiește și publică programul, aprobă cererile și administrează datele.
- **Angajatul** își vede turele și programul secției, trimite cereri și primește notificări.

Relațiile dintre cazurile de utilizare:
- „Generează programul” **include** verificarea regulilor de planificare.
- Cererea de disponibilitate poate fi **extinsă** cu completarea automată prin AI.

## 3. Diagrama de secvență – „Generează și publică programul lunar”

![Diagrama de secvență](diagrama-secventa-generare.png)

Sursa diagramei este în `diagrama-secventa-generare.mmd`. GitHub o afișează și direct, din blocul de mai jos:

```mermaid
sequenceDiagram
  autonumber
  actor M as Manager
  participant UI as Aplicația web<br/>(ScheduleView)
  participant C as ScheduleController
  participant S as ScheduleService
  participant R as Repository-uri
  participant G as ScheduleGenerator
  participant K as ConstraintChecker
  participant N as NotificationService
  actor A as Angajat<br/>(web / mobil)

  M->>UI: alege secția și luna, apasă „Generează”
  UI->>C: POST /api/schedules/generate<br/>{departmentId, year, month}
  C->>S: generate(request)
  S->>R: caută programul lunii<br/>(findByDepartmentIdAndYearAndMonth)
  alt programul e deja publicat
    S-->>C: eroare 409 Conflict
    C-->>UI: „Schedule is already published”
  else ciornă nouă sau regenerare
    S->>R: angajații activi, necesarul pe ture,<br/>concediile aprobate (findLeavesInPeriod),<br/>disponibilitățile aprobate
    R-->>S: datele din MySQL
    S->>G: generate(luna, necesar, angajați, concedii, disponibilități)
    loop fiecare zi → fiecare tură → fiecare loc de ocupat
      G->>K: canWork(angajat, rol, zi, tură)
      K-->>G: da / nu
      Note over K: rol potrivit, nu e în concediu,<br/>o tură pe zi, minim 11 ore odihnă,<br/>ore maxime pe săptămână, disponibilitate
      G->>G: dintre eligibili îl alege pe cel<br/>cu cele mai puține ore (echitate)
    end
    G-->>S: turele atribuite + locurile neacoperite
    S->>R: saveAll(ture) într-o tranzacție
    S-->>C: GenerateScheduleResponse
    C-->>UI: 200 OK
    UI-->>M: grila programului (ciornă) + locuri neacoperite
  end

  M->>UI: verifică grila și apasă „Publică”
  UI->>C: PUT /api/schedules/{id}/publish
  C->>S: publish(id)
  S->>R: status = PUBLISHED
  loop fiecare angajat activ din secție
    S->>N: notify(angajat, „Programul a fost publicat. Ai X ture.”)
    N->>R: salvează notificarea
    N-)A: mesaj WebSocket, pe loc
  end
  S-->>C: programul publicat
  C-->>UI: 200 OK, programul e vizibil pentru angajați
```
