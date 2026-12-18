<!-- [Intrare] [Meniu] scheletul site-ului: meniul lateral, cine e logat, butonul Iesire, ecranul curent -->
<template>
  <v-app>
    <!-- Nimeni logat -> ecranul de login ocupa toata pagina -->
    <login-view v-if="!user" @login="login" />

    <template v-else>
      <!-- Meniul lateral: fix pe ecrane late, ascuns (cu buton) pe telefon -->
      <v-navigation-drawer v-model="drawer" :permanent="wide" color="ink" width="236">
        <div class="brand">
          <span class="brand-mark" aria-hidden="true"></span>
          <span class="brand-name">Gardă</span>
        </div>

        <v-list nav density="comfortable" class="menu">
          <v-list-item v-for="item in menu" :key="item.value" :prepend-icon="item.icon" :title="item.title"
                       :active="tab === item.value" @click="selectTab(item.value)" />
        </v-list>

        <!-- Jos in meniu: cine e logat si iesirea -->
        <template #append>
          <div class="who">
            <div class="who-name">{{ user.name }}</div>
            <div class="who-role">{{ user.role === 'MANAGER' ? 'Toate secțiile' : (user.departmentName || 'Angajat') }}</div>
            <v-btn variant="outlined" size="small" class="mt-3" @click="logout">Ieșire</v-btn>
          </div>
        </template>
      </v-navigation-drawer>

      <!-- Bara de sus doar pe ecrane inguste: buton pentru meniu -->
      <v-app-bar v-if="!wide" flat color="ink" density="comfortable">
        <v-app-bar-nav-icon @click="drawer = !drawer" />
        <v-app-bar-title class="brand-name">Gardă</v-app-bar-title>
      </v-app-bar>

      <v-main>
        <!-- Clopotelul de notificari, doar pentru angajat -->
        <div v-if="user.role === 'EMPLOYEE'" class="main-top">
          <notification-bell :staff-id="user.staffId" />
        </div>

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
      </v-main>
    </template>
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

// Meniurile pe roluri; icon = pictograma din Material Design Icons
const MANAGER_MENU = [
  { title: 'Program', value: 'schedule', icon: 'mdi-calendar-month' },
  { title: 'Disponibilitate', value: 'availability', icon: 'mdi-calendar-remove' },
  { title: 'Concedii', value: 'leaves', icon: 'mdi-beach' },
  { title: 'Angajați', value: 'staff', icon: 'mdi-account-group' },
  { title: 'Secții', value: 'departments', icon: 'mdi-hospital-building' },
  { title: 'Ture și necesar', value: 'coverage', icon: 'mdi-clock-outline' }
]

const EMPLOYEE_MENU = [
  { title: 'Turele mele', value: 'myShifts', icon: 'mdi-calendar-account' },
  { title: 'Programul secției', value: 'departmentSchedule', icon: 'mdi-calendar-month' },
  { title: 'Cererile mele', value: 'myRequests', icon: 'mdi-file-document-edit-outline' }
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
      tab: null,
      drawer: true
    }
  },

  computed: {
    menu() {
      return this.user && this.user.role === 'MANAGER' ? MANAGER_MENU : EMPLOYEE_MENU
    },

    // Ecran lat (laptop) -> meniul ramane mereu vizibil
    wide() {
      return this.$vuetify.display.mdAndUp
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

    selectTab(value) {
      this.tab = value
      // Pe telefon, meniul se inchide dupa alegere
      if (!this.wide) {
        this.drawer = false
      }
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

<style scoped>
.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 22px 20px 18px;
}

/* Semnul aplicatiei: un cerc jumatate zi (chihlimbar), jumatate noapte (indigo) */
.brand-mark {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(90deg, var(--day) 50%, #5E6BB5 50%);
  box-shadow: 0 0 0 3px rgba(255, 255, 255, 0.12);
}

.brand-name {
  font-size: 1.45rem;
  font-weight: 700;
  letter-spacing: -0.02em;
}

/* Elementul activ din meniu: fundal discret si o bara chihlimbar in stanga */
.menu :deep(.v-list-item--active) {
  box-shadow: inset 3px 0 0 var(--day);
}

.who {
  padding: 16px 20px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.12);
}

.who-name {
  font-weight: 600;
}

.who-role {
  font-size: 0.85rem;
  opacity: 0.7;
}

.main-top {
  display: flex;
  justify-content: flex-end;
  padding: 12px 24px 0;
}
</style>
