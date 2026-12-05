<template>
  <v-app>
    <v-app-bar color="primary" density="comfortable">
      <v-app-bar-title>Planificare ture – Spital</v-app-bar-title>

      <!-- Dreapta: clopotelul (doar pentru angajat), cine e logat si iesirea -->
      <template v-if="user" #append>
        <notification-bell v-if="user.role === 'EMPLOYEE'" :staff-id="user.staffId" />
        <v-chip class="mx-2" variant="outlined">
          {{ user.role === 'MANAGER' ? 'Manager' : user.name }}
        </v-chip>
        <v-btn variant="text" @click="logout">Ieșire</v-btn>
      </template>
    </v-app-bar>

    <v-main>
      <!-- Nimeni logat -> ecranul de login -->
      <login-view v-if="!user" @login="login" />

      <template v-else>
        <!-- Meniul depinde de rol: managerul administreaza, angajatul vede ce il priveste -->
        <v-tabs v-model="tab" color="primary" show-arrows>
          <v-tab v-for="item in menu" :key="item.value" :value="item.value">{{ item.title }}</v-tab>
        </v-tabs>
        <v-divider />

        <!-- Ecranele managerului -->
        <template v-if="user.role === 'MANAGER'">
          <schedule-view v-if="tab === 'schedule'" />
          <availability-requests-view v-if="tab === 'availability'" />
          <leave-requests-view v-if="tab === 'leaves'" />
          <staff-view v-if="tab === 'staff'" />
          <departments-view v-if="tab === 'departments'" />
          <coverage-view v-if="tab === 'coverage'" />
        </template>

        <!-- Ecranele angajatului: primesc id-ul lui, deci vad doar datele proprii -->
        <template v-else>
          <my-shifts-view v-if="tab === 'myShifts'" :staff-id="user.staffId" />
          <department-schedule-view v-if="tab === 'departmentSchedule'" :staff-id="user.staffId"
                                    :department-id="user.departmentId" />
          <my-requests-view v-if="tab === 'myRequests'" :staff-id="user.staffId" />
        </template>
      </template>
    </v-main>
  </v-app>
</template>

<script>
import LoginView from './components/LoginView.vue'
import NotificationBell from './components/NotificationBell.vue'
import ScheduleView from './components/ScheduleView.vue'
import AvailabilityRequestsView from './components/AvailabilityRequestsView.vue'
import LeaveRequestsView from './components/LeaveRequestsView.vue'
import StaffView from './components/StaffView.vue'
import DepartmentsView from './components/DepartmentsView.vue'
import CoverageView from './components/CoverageView.vue'
import MyShiftsView from './components/MyShiftsView.vue'
import DepartmentScheduleView from './components/DepartmentScheduleView.vue'
import MyRequestsView from './components/MyRequestsView.vue'

const MANAGER_MENU = [
  { title: 'Program', value: 'schedule' },
  { title: 'Disponibilitate', value: 'availability' },
  { title: 'Concedii', value: 'leaves' },
  { title: 'Angajați', value: 'staff' },
  { title: 'Secții', value: 'departments' },
  { title: 'Ture și necesar', value: 'coverage' }
]

const EMPLOYEE_MENU = [
  { title: 'Turele mele', value: 'myShifts' },
  { title: 'Programul secției', value: 'departmentSchedule' },
  { title: 'Cererile mele', value: 'myRequests' }
]

export default {
  name: 'App',

  components: {
    LoginView,
    NotificationBell,
    ScheduleView,
    AvailabilityRequestsView,
    LeaveRequestsView,
    StaffView,
    DepartmentsView,
    CoverageView,
    MyShiftsView,
    DepartmentScheduleView,
    MyRequestsView
  },

  data() {
    return {
      user: this.loadSavedUser(),
      tab: null
    }
  },

  computed: {
    menu() {
      return this.user && this.user.role === 'MANAGER' ? MANAGER_MENU : EMPLOYEE_MENU
    }
  },

  // La fiecare schimbare de tab, il tinem minte (ca sa ramanem pe el dupa refresh)
  watch: {
    tab(value) {
      if (value) {
        window.localStorage.setItem('tab', value)
      }
    }
  },

  created() {
    if (this.user) {
      // Revenim pe tab-ul salvat, daca exista in meniul rolului curent; altfel primul tab
      const savedTab = window.localStorage.getItem('tab')
      const exists = this.menu.some(item => item.value === savedTab)
      this.tab = exists ? savedTab : this.menu[0].value
    }
  },

  methods: {
    // Tinem minte cine e logat si dupa un refresh al paginii (in browser, localStorage)
    loadSavedUser() {
      const saved = window.localStorage.getItem('user')
      return saved ? JSON.parse(saved) : null
    },

    login(user) {
      this.user = user
      window.localStorage.setItem('user', JSON.stringify(user))
      this.tab = this.menu[0].value
    },

    logout() {
      this.user = null
      window.localStorage.removeItem('user')
      window.localStorage.removeItem('tab')
    }
  }
}
</script>
