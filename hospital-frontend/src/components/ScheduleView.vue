<!-- [Program] ecranul managerului: alege sectia si luna, Genereaza, Publica -->
<template>
  <v-container fluid>
    <page-header title="Program lunar"
                 subtitle="Alege secția și luna, generează programul, verifică-l, apoi publică-l pentru angajați." />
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

    <schedule-grid v-if="schedule" class="mb-6" :staff="departmentStaff" :assignments="assignments"
                   :year="Number(year)" :month="month" clickable @select="selectedAssignment = $event" />

    <replace-shift-dialog :assignment="selectedAssignment" @close="selectedAssignment = null"
                          @replaced="onReplaced" />

    <schedule-chat v-if="schedule" :schedule-id="schedule.id" />
  </v-container>
</template>

<script>
import api, { errorMessage, MONTHS } from '@/api'
import ScheduleGrid from './ScheduleGrid.vue'
import ScheduleChat from './ScheduleChat.vue'
import ReplaceShiftDialog from './ReplaceShiftDialog.vue'

export default {
  name: 'ScheduleView',

  components: { ScheduleGrid, ScheduleChat, ReplaceShiftDialog },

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
      selectedAssignment: null,   // tura apasata in grila (pentru inlocuire)
      error: ''
    }
  },

  computed: {
    isPublished() {
      return this.schedule !== null && this.schedule.status === 'PUBLISHED'
    },

    // Angajatii activi ai sectiei, plus cei inactivi care inca au ture in acest program
    // (ca managerul sa vada ce ture trebuie mutate de pe ei)
    departmentStaff() {
      const withShifts = new Set(this.assignments.map(a => a.staff.id))
      return this.staff.filter(person =>
        person.department.id === this.departmentId && (person.active || withShifts.has(person.id)))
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

    // Dupa o inlocuire: inchidem fereastra si reincarcam turele
    async onReplaced() {
      this.selectedAssignment = null
      try {
        this.assignments = (await api.get('/schedules/' + this.schedule.id + '/assignments')).data
      } catch (e) {
        this.error = errorMessage(e)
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
