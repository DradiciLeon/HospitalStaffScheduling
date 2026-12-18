<!-- [Program] [Programul secției] grila lunara cu turele Z/N (folosita la manager si la angajat) -->
<template>
  <div>
    <!-- Legenda: ce inseamna culorile -->
    <div class="legend">
      <span><i class="swatch day"></i>Zi (Z)</span>
      <span><i class="swatch night"></i>Noapte (N)</span>
      <span><i class="swatch weekend"></i>Weekend</span>
      <span v-if="clickable" class="hint">Apasă pe o tură ca să o dai altui coleg.</span>
    </div>

    <!-- Grila lunara: un rand pe angajat, o coloana pe zi -->
    <div class="grid-wrapper">
      <table class="grid">
        <thead>
          <tr>
            <th class="name-column">Angajat</th>
            <th v-for="day in days" :key="day.number" :class="{ weekend: day.weekend, today: day.today }">
              <span class="day-number">{{ day.number }}</span>
              <span class="day-letter">{{ day.letter }}</span>
            </th>
            <th class="total-column">Total</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="person in sortedStaff" :key="person.id" :class="{ highlighted: person.id === highlightStaffId }">
            <td class="name-column">
              <span class="person-name">{{ person.name }}</span>
              <span class="person-role">{{ person.role === 'DOCTOR' ? 'medic' : 'asistent(ă)' }}</span>
              <span v-if="!person.active" class="person-inactive">inactiv</span>
            </td>
            <td v-for="day in days" :key="day.number" :class="{ weekend: day.weekend, today: day.today }">
              <template v-if="cells[person.id + '-' + day.number]">
                <!-- La manager tura e buton (se poate inlocui); la angajat e doar afisata -->
                <button v-if="clickable" type="button" class="shift clickable"
                        :class="shiftClass(cells[person.id + '-' + day.number])"
                        :title="shiftTitle(cells[person.id + '-' + day.number])"
                        @click="$emit('select', cells[person.id + '-' + day.number])">
                  {{ shiftLetter(cells[person.id + '-' + day.number]) }}
                </button>
                <span v-else class="shift" :class="shiftClass(cells[person.id + '-' + day.number])"
                      :title="shiftTitle(cells[person.id + '-' + day.number])">
                  {{ shiftLetter(cells[person.id + '-' + day.number]) }}
                </span>
              </template>
            </td>
            <td class="total-column">{{ totals[person.id] || 0 }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
// Prima litera a zilei saptamanii, in ordinea din JavaScript (0 = duminica)
const DAY_LETTERS = ['D', 'L', 'M', 'M', 'J', 'V', 'S']

export default {
  name: 'ScheduleGrid',

  // Primeste datele de la ecranul parinte; grila doar le afiseaza
  props: {
    staff: { type: Array, required: true },
    assignments: { type: Array, required: true },
    year: { type: Number, required: true },
    month: { type: Number, required: true },
    // Optional: randul angajatului logat apare evidentiat
    highlightStaffId: { type: Number, default: null },
    // Optional: turele se pot apasa (managerul le poate inlocui)
    clickable: { type: Boolean, default: false }
  },

  // Anunta ecranul parinte ce tura a fost apasata
  emits: ['select'],

  computed: {
    // Intai medicii, apoi asistentele, fiecare grup alfabetic
    sortedStaff() {
      return [...this.staff].sort((a, b) => a.role.localeCompare(b.role) || a.name.localeCompare(b.name))
    },

    // Zilele lunii, cu litera zilei, weekend si ziua de azi
    days() {
      const today = new Date()
      const daysInMonth = new Date(this.year, this.month, 0).getDate()
      const result = []
      for (let number = 1; number <= daysInMonth; number++) {
        const date = new Date(this.year, this.month - 1, number)
        const weekDay = date.getDay()
        result.push({
          number,
          letter: DAY_LETTERS[weekDay],
          weekend: weekDay === 0 || weekDay === 6,
          today: date.toDateString() === today.toDateString()
        })
      }
      return result
    },

    // Cauta rapid tura unei persoane intr-o zi: cheia "idAngajat-zi" -> tura (cu tipul ei)
    cells() {
      const result = {}
      for (const assignment of this.assignments) {
        const day = Number(assignment.workDate.substring(8, 10))
        result[assignment.staff.id + '-' + day] = assignment
      }
      return result
    },

    totals() {
      const result = {}
      for (const assignment of this.assignments) {
        result[assignment.staff.id] = (result[assignment.staff.id] || 0) + 1
      }
      return result
    }
  },

  methods: {
    // Tura de noapte se termina "mai devreme" decat incepe (19:00 -> 07:00)
    isNight(assignment) {
      return assignment.shiftType.endTime < assignment.shiftType.startTime
    },

    shiftClass(assignment) {
      return this.isNight(assignment) ? 'night' : 'day'
    },

    shiftLetter(assignment) {
      return assignment.shiftType.name.charAt(0)
    },

    // Textul care apare cand tii mouse-ul pe tura
    shiftTitle(assignment) {
      const type = assignment.shiftType
      return assignment.staff.name + ', ' + assignment.workDate + ', ' + type.name + ' ' +
        type.startTime.substring(0, 5) + '–' + type.endTime.substring(0, 5)
    }
  }
}
</script>

<style scoped>
.legend {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  align-items: center;
  margin-bottom: 12px;
  font-size: 0.875rem;
  color: var(--muted);
}

.swatch {
  display: inline-block;
  width: 14px;
  height: 14px;
  border-radius: 3px;
  margin-right: 7px;
  vertical-align: -2px;
}

.swatch.day {
  background: var(--day);
}

.swatch.night {
  background: var(--night);
}

.swatch.weekend {
  background: #E6ECEA;
  border: 1px solid var(--line);
}

.hint {
  margin-left: auto;
}

/* Tabelul are ~33 de coloane, deci permitem derularea pe orizontala */
.grid-wrapper {
  overflow-x: auto;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
}

.grid {
  border-collapse: separate;
  border-spacing: 0;
  width: 100%;
  font-variant-numeric: tabular-nums;
}

.grid th,
.grid td {
  text-align: center;
  padding: 4px 2px;
  border-bottom: 1px solid #EDF1EF;
}

.grid thead th {
  padding: 10px 2px 8px;
  font-weight: 600;
  color: var(--muted);
}

.day-number {
  display: block;
  font-size: 0.85rem;
  color: var(--ink);
}

.day-letter {
  display: block;
  font-size: 0.7rem;
}

.weekend {
  background: #F3F6F5;
}

/* Ziua de azi: linie verde sus, ca sa o gasesti repede */
thead th.today {
  box-shadow: inset 0 3px 0 var(--scrub);
}

/* Coloana cu nume ramane pe loc cand derulezi spre dreapta */
.name-column {
  position: sticky;
  left: 0;
  z-index: 1;
  background: #fff;
  text-align: left !important;
  padding: 6px 14px !important;
  min-width: 200px;
  white-space: nowrap;
  border-right: 1px solid var(--line);
}

.person-name {
  font-weight: 600;
}

.person-role {
  margin-left: 6px;
  font-size: 0.8rem;
  color: var(--muted);
}

.person-inactive {
  margin-left: 6px;
  font-size: 0.75rem;
  color: #B3261E;
}

.total-column {
  font-weight: 700;
  padding: 0 14px !important;
}

/* Randul angajatului logat */
.highlighted td,
.highlighted .name-column {
  background: #E4F1EF;
}

/* Blocul unei ture: plin, colorat, ca un magnet pe tabla de garda */
.shift {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  border: 0;
  border-radius: 5px;
  font: inherit;
  font-size: 0.75rem;
  font-weight: 700;
}

.shift.day {
  background: var(--day);
  color: var(--ink);
}

.shift.night {
  background: var(--night);
  color: #fff;
}

.shift.clickable {
  cursor: pointer;
}

.shift.clickable:hover {
  outline: 2px solid var(--scrub);
  outline-offset: 1px;
}
</style>
