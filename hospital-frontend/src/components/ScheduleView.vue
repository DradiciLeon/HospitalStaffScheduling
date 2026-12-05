<template>
  <v-container fluid>
    <h2 class="text-h5 mb-4">Program lunar</h2>
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <!-- Alegerea sectiei si a lunii; la orice schimbare se incarca programul existent -->
    <v-row>
      <v-col cols="12" md="3">
        <v-select v-model="departmentId" :items="departments" item-title="name" item-value="id" label="Secție" />
      </v-col>
      <v-col cols="6" md="2">
        <v-select v-model="month" :items="monthOptions" label="Luna" />
      </v-col>
      <v-col cols="6" md="2">
        <v-text-field v-model.number="year" type="number" label="Anul" />
      </v-col>
      <v-col cols="12" md="5" class="d-flex align-center">
        <v-btn color="primary" class="mr-2" :loading="generating" :disabled="!departmentId || isPublished"
               @click="generate">
          {{ schedule ? 'Regenerează' : 'Generează program' }}
        </v-btn>
        <v-btn color="success" :disabled="!schedule || isPublished" @click="publish">Publică</v-btn>
      </v-col>
    </v-row>

    <div v-if="schedule" class="mb-4">
      <v-chip :color="isPublished ? 'success' : 'grey'" class="mr-2">
        {{ isPublished ? 'Publicat – vizibil pentru angajați' : 'Ciornă – se mai poate regenera' }}
      </v-chip>
      {{ assignments.length }} ture atribuite
    </div>
    <p v-else-if="departmentId" class="mb-4">Nu există încă un program pentru luna aleasă.</p>

    <!-- Rezultatul generarii: locurile pe care algoritmul nu le-a putut acoperi -->
    <v-alert v-if="uncoveredSlots.length" type="warning" class="mb-4">
      <strong>Locuri neacoperite ({{ uncoveredSlots.length }}):</strong>
      <div v-for="uncovered in uncoveredSlots" :key="uncovered">{{ uncovered }}</div>
    </v-alert>
    <v-alert v-else-if="justGenerated" type="success" class="mb-4">Toate turele au fost acoperite.</v-alert>

    <!-- Grila: un rand pe angajat, o coloana pe zi; Z = zi, N = noapte -->
    <div v-if="schedule" class="grid-wrapper mb-6">
      <v-table density="compact" class="schedule-grid">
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
          <tr v-for="person in departmentStaff" :key="person.id">
            <td class="name-column">
              {{ person.name }} <small class="text-medium-emphasis">{{ person.role === 'DOCTOR' ? 'medic' : 'asist.' }}</small>
            </td>
            <td v-for="day in days" :key="day.number" class="text-center px-1" :class="{ weekend: day.weekend }">
              <v-chip v-if="cells[person.id + '-' + day.number]" size="x-small" variant="flat"
                      :color="isNight(cells[person.id + '-' + day.number]) ? 'indigo' : 'amber-darken-2'">
                {{ cells[person.id + '-' + day.number].name.charAt(0) }}
              </v-chip>
            </td>
            <td class="text-center">{{ totals[person.id] || 0 }}</td>
          </tr>
        </tbody>
      </v-table>
    </div>

    <schedule-chat v-if="schedule" :schedule-id="schedule.id" />
  </v-container>
</template>

<script>
import api, { errorMessage, MONTHS } from '@/api'
import ScheduleChat from './ScheduleChat.vue'

// Prima litera a zilei saptamanii, in ordinea din JavaScript (0 = duminica)
const DAY_LETTERS = ['D', 'L', 'M', 'M', 'J', 'V', 'S']

export default {
  name: 'ScheduleView',

  components: { ScheduleChat },

  data() {
    // Implicit propunem luna urmatoare, ca un manager care planifica din timp
    const today = new Date()
    const nextMonth = today.getMonth() + 2   // getMonth() incepe de la 0
    return {
      departments: [],
      staff: [],
      departmentId: null,
      month: nextMonth > 12 ? 1 : nextMonth,
      year: nextMonth > 12 ? today.getFullYear() + 1 : today.getFullYear(),
      monthOptions: MONTHS.map((name, index) => ({ title: name, value: index + 1 })),
      schedule: null,
      assignments: [],
      uncoveredSlots: [],
      justGenerated: false,
      generating: false,
      error: ''
    }
  },

  computed: {
    isPublished() {
      return this.schedule !== null && this.schedule.status === 'PUBLISHED'
    },

    // Angajatii sectiei: intai medicii, apoi asistentele, fiecare grup alfabetic
    departmentStaff() {
      return this.staff
        .filter(person => person.department.id === this.departmentId)
        .sort((a, b) => a.role.localeCompare(b.role) || a.name.localeCompare(b.name))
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

    // Cauta rapid tura unei persoane intr-o zi: cheia "idAngajat-zi" -> tipul de tura
    cells() {
      const result = {}
      for (const assignment of this.assignments) {
        const day = Number(assignment.workDate.substring(8, 10))
        result[assignment.staff.id + '-' + day] = assignment.shiftType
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

  // La schimbarea sectiei sau a lunii, incarcam programul corespunzator
  watch: {
    departmentId: 'loadSchedule',
    month: 'loadSchedule',
    year: 'loadSchedule'
  },

  async mounted() {
    try {
      this.departments = (await api.get('/departments')).data
      this.staff = (await api.get('/staff')).data
    } catch (e) {
      this.error = errorMessage(e)
    }
  },

  methods: {
    // Tura de noapte se termina "mai devreme" decat incepe (19:00 -> 07:00)
    isNight(shiftType) {
      return shiftType.endTime < shiftType.startTime
    },

    async loadSchedule() {
      this.schedule = null
      this.assignments = []
      this.uncoveredSlots = []
      this.justGenerated = false
      this.error = ''
      if (!this.departmentId) {
        return
      }
      try {
        const schedules = (await api.get('/schedules')).data
        this.schedule = schedules.find(s =>
          s.department.id === this.departmentId && s.year === Number(this.year) && s.month === this.month) || null
        if (this.schedule) {
          this.assignments = (await api.get('/schedules/' + this.schedule.id + '/assignments')).data
        }
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async generate() {
      this.error = ''
      this.generating = true
      try {
        const response = await api.post('/schedules/generate', {
          departmentId: this.departmentId,
          year: Number(this.year),
          month: this.month
        })
        this.schedule = response.data.schedule
        this.uncoveredSlots = response.data.uncoveredSlots
        this.justGenerated = true
        this.assignments = (await api.get('/schedules/' + this.schedule.id + '/assignments')).data
      } catch (e) {
        this.error = errorMessage(e)
      } finally {
        this.generating = false
      }
    },

    async publish() {
      if (!window.confirm('După publicare, programul nu mai poate fi regenerat. Continui?')) {
        return
      }
      this.error = ''
      try {
        // Serverul trimite si notificarile live catre angajatii sectiei
        this.schedule = (await api.put('/schedules/' + this.schedule.id + '/publish')).data
      } catch (e) {
        this.error = errorMessage(e)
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
</style>
