<template>
  <!-- Grila lunara: un rand pe angajat, o coloana pe zi; Z = zi (galben), N = noapte (albastru) -->
  <div class="grid-wrapper">
    <v-table density="compact">
      <thead>
        <tr>
          <th class="name-column">Angajat</th>
          <th v-for="day in days" :key="day.number" class="text-center" :class="{ weekend: day.weekend }">
            {{ day.number }}<br><small>{{ day.letter }}</small>
          </th>
          <th class="text-center">Total</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="person in sortedStaff" :key="person.id" :class="{ highlighted: person.id === highlightStaffId }">
          <td class="name-column">
            {{ person.name }} <small class="text-medium-emphasis">{{ person.role === 'DOCTOR' ? 'medic' : 'asist.' }}</small>
            <small v-if="!person.active" class="text-error"> (inactiv)</small>
          </td>
          <td v-for="day in days" :key="day.number" class="text-center px-1" :class="{ weekend: day.weekend }">
            <!-- Click pe tura (doar daca grila e "clickable", adica la manager) -> fereastra de inlocuire -->
            <v-chip v-if="cells[person.id + '-' + day.number]" size="x-small" variant="flat"
                    :color="isNight(cells[person.id + '-' + day.number].shiftType) ? 'indigo' : 'amber-darken-2'"
                    :class="{ clickable }" @click="onCellClick(cells[person.id + '-' + day.number])">
              {{ cells[person.id + '-' + day.number].shiftType.name.charAt(0) }}
            </v-chip>
          </td>
          <td class="text-center">{{ totals[person.id] || 0 }}</td>
        </tr>
      </tbody>
    </v-table>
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

    // Zilele lunii, cu litera zilei si marcaj pentru weekend
    days() {
      const daysInMonth = new Date(this.year, this.month, 0).getDate()
      const result = []
      for (let number = 1; number <= daysInMonth; number++) {
        const weekDay = new Date(this.year, this.month - 1, number).getDay()
        result.push({ number, letter: DAY_LETTERS[weekDay], weekend: weekDay === 0 || weekDay === 6 })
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
    isNight(shiftType) {
      return shiftType.endTime < shiftType.startTime
    },

    onCellClick(assignment) {
      if (this.clickable) {
        this.$emit('select', assignment)
      }
    }
  }
}
</script>

<style scoped>
/* Tabelul are ~33 de coloane, deci permitem derularea pe orizontala */
.grid-wrapper {
  overflow-x: auto;
}

.name-column {
  white-space: nowrap;
  min-width: 190px;
}

.weekend {
  background-color: #f3f3f3;
}

.highlighted {
  background-color: #e3f2fd;
}

.clickable {
  cursor: pointer;
}
</style>
