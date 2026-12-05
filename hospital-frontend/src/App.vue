<template>
  <v-app>
    <v-app-bar color="primary" density="comfortable">
      <v-app-bar-title>Planificare ture – Spital</v-app-bar-title>
    </v-app-bar>

    <v-main>
      <!-- Meniul: fiecare tab afiseaza un ecran (o componenta) -->
      <v-tabs v-model="tab" color="primary" show-arrows>
        <v-tab value="schedule">Program</v-tab>
        <v-tab value="leaves">Concedii</v-tab>
        <v-tab value="constraints">Constrângeri AI</v-tab>
        <v-tab value="staff">Angajați</v-tab>
        <v-tab value="departments">Secții</v-tab>
        <v-tab value="coverage">Ture și necesar</v-tab>
        <v-tab value="employee">Vedere angajat</v-tab>
      </v-tabs>
      <v-divider />

      <!-- v-if: ecranul se creeaza din nou la fiecare deschidere, deci datele sunt mereu proaspete -->
      <schedule-view v-if="tab === 'schedule'" />
      <leave-requests-view v-if="tab === 'leaves'" />
      <constraints-view v-if="tab === 'constraints'" />
      <staff-view v-if="tab === 'staff'" />
      <departments-view v-if="tab === 'departments'" />
      <coverage-view v-if="tab === 'coverage'" />
      <employee-view v-if="tab === 'employee'" />
    </v-main>
  </v-app>
</template>

<script>
import ScheduleView from './components/ScheduleView.vue'
import LeaveRequestsView from './components/LeaveRequestsView.vue'
import ConstraintsView from './components/ConstraintsView.vue'
import StaffView from './components/StaffView.vue'
import DepartmentsView from './components/DepartmentsView.vue'
import CoverageView from './components/CoverageView.vue'
import EmployeeView from './components/EmployeeView.vue'

export default {
  name: 'App',

  components: {
    ScheduleView,
    LeaveRequestsView,
    ConstraintsView,
    StaffView,
    DepartmentsView,
    CoverageView,
    EmployeeView
  },

  data: () => ({
    tab: 'schedule'
  })
}
</script>
