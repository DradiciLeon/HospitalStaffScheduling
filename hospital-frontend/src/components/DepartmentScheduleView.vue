<!-- [Programul secției] ecranul angajatului: grila publicata a sectiei, cu randul lui evidentiat -->
<template>
  <v-container fluid>
    <page-header title="Programul secției" subtitle="Programul publicat al secției tale. Rândul tău este evidențiat." />
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <v-row>
      <v-col cols="6" md="3">
        <v-select v-model="month" :items="monthOptions" label="Luna" />
      </v-col>
      <v-col cols="6" md="2">
        <v-text-field v-model.number="year" type="number" label="Anul" />
      </v-col>
    </v-row>

    <!-- Ciornele nu se arata: angajatii vad doar ce a publicat managerul -->
    <p v-if="!schedule" class="text-medium-emphasis">Programul pentru această lună nu a fost încă publicat.</p>
    <schedule-grid v-else :staff="departmentStaff" :assignments="assignments" :year="Number(year)" :month="month"
                   :highlight-staff-id="staffId" />
  </v-container>
</template>

<script>
import api, { errorMessage, MONTHS } from '@/api'
import ScheduleGrid from './ScheduleGrid.vue'

export default {
  name: 'DepartmentScheduleView',

  components: { ScheduleGrid },

  props: {
    staffId: { type: Number, required: true },
    departmentId: { type: Number, required: true }
  },

  data() {
    const today = new Date()
    const nextMonth = today.getMonth() + 2
    return {
      month: nextMonth > 12 ? 1 : nextMonth,
      year: nextMonth > 12 ? today.getFullYear() + 1 : today.getFullYear(),
      monthOptions: MONTHS.map((name, index) => ({ title: name, value: index + 1 })),
      staff: [],
      schedule: null,
      assignments: [],
      error: ''
    }
  },

  computed: {
    // Activii sectiei, plus inactivii care au ture in programul afisat
    departmentStaff() {
      const withShifts = new Set(this.assignments.map(a => a.staff.id))
      return this.staff.filter(person =>
        person.department.id === this.departmentId && (person.active || withShifts.has(person.id)))
    }
  },

  watch: {
    month: 'loadSchedule',
    year: 'loadSchedule'
  },

  async mounted() {
    try {
      this.staff = (await api.get('/staff')).data
    } catch (e) {
      this.error = errorMessage(e)
    }
    this.loadSchedule()
  },

  methods: {
    async loadSchedule() {
      this.schedule = null
      this.assignments = []
      try {
        const schedules = (await api.get('/schedules')).data
        this.schedule = schedules.find(s =>
          s.department.id === this.departmentId && s.year === Number(this.year) && s.month === this.month &&
          s.status === 'PUBLISHED') || null
        if (this.schedule) {
          this.assignments = (await api.get('/schedules/' + this.schedule.id + '/assignments')).data
        }
      } catch (e) {
        this.error = errorMessage(e)
      }
    }
  }
}
</script>
