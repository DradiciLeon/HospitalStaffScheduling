<template>
  <v-container>
    <h2 class="text-h5 mb-2">Vedere angajat</h2>
    <p class="mb-4 text-medium-emphasis">
      Aplicația așa cum o vede un angajat: turele lui, notificările (live) și cererile de concediu.
    </p>
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <v-autocomplete v-model="staffId" :items="staff" item-title="name" item-value="id"
                    label="Alege angajatul" style="max-width: 400px" />

    <template v-if="staffId">
      <v-row>
        <!-- Notificari: cele vechi din baza + cele noi primite live prin WebSocket -->
        <v-col cols="12" md="6">
          <v-card class="pa-4 mb-4">
            <div class="d-flex align-center mb-2">
              <h3 class="text-h6 mr-2">Notificări</h3>
              <v-chip :color="live ? 'success' : 'grey'" size="small">{{ live ? 'live' : 'deconectat' }}</v-chip>
            </div>
            <p v-if="notifications.length === 0" class="text-medium-emphasis">Nicio notificare.</p>
            <div v-for="notification in notifications" :key="notification.id" class="mb-2">
              <small class="text-medium-emphasis">{{ formatDateTime(notification.createdAt) }}</small><br>
              {{ notification.message }}
            </div>
          </v-card>
        </v-col>

        <v-col cols="12" md="6">
          <v-card class="pa-4 mb-4">
            <h3 class="text-h6 mb-2">Cere concediu</h3>
            <v-text-field v-model="leaveForm.startDate" type="date" label="De la" />
            <v-text-field v-model="leaveForm.endDate" type="date" label="Până la" />
            <v-text-field v-model="leaveForm.reason" label="Motiv" />
            <v-btn color="primary" @click="requestLeave">Trimite cererea</v-btn>

            <h4 class="text-subtitle-1 mt-4">Cererile mele</h4>
            <div v-for="leave in leaves" :key="leave.id">
              {{ leave.startDate }} – {{ leave.endDate }}: <strong>{{ leaveStatus(leave.status) }}</strong>
            </div>
          </v-card>
        </v-col>
      </v-row>

      <!-- Doar programele publicate; ciornele nu sunt vizibile angajatilor -->
      <h3 class="text-h6 mb-2">Turele mele ({{ shifts.length }})</h3>
      <v-table density="compact">
        <thead>
          <tr>
            <th>Data</th>
            <th>Tura</th>
            <th>Interval</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="shift in shifts" :key="shift.id">
            <td>{{ shift.workDate }}</td>
            <td>{{ shift.shiftType.name }}</td>
            <td>{{ shift.shiftType.startTime.substring(0, 5) }} – {{ shift.shiftType.endTime.substring(0, 5) }}</td>
          </tr>
        </tbody>
      </v-table>
    </template>
  </v-container>
</template>

<script>
import api, { errorMessage, NOTIFICATIONS_SOCKET_URL } from '@/api'

export default {
  name: 'EmployeeView',

  data() {
    return {
      staff: [],
      staffId: null,
      shifts: [],
      leaves: [],
      notifications: [],
      leaveForm: { startDate: '', endDate: '', reason: '' },
      socket: null,
      live: false,
      error: ''
    }
  },

  watch: {
    // Alt angajat ales -> incarcam datele lui si ne conectam la notificarile lui
    staffId() {
      this.loadEmployee()
      this.connect()
    }
  },

  async mounted() {
    try {
      this.staff = (await api.get('/staff')).data
    } catch (e) {
      this.error = errorMessage(e)
    }
  },

  // La inchiderea ecranului inchidem si conexiunea live
  beforeUnmount() {
    this.disconnect()
  },

  methods: {
    // "2026-12-05T06:48:03.123" -> "2026-12-05 06:48"
    formatDateTime(value) {
      return value.replace('T', ' ').substring(0, 16)
    },

    leaveStatus(status) {
      if (status === 'APPROVED') return 'aprobat'
      if (status === 'REJECTED') return 'respins'
      return 'în așteptare'
    },

    async loadEmployee() {
      this.error = ''
      try {
        this.shifts = (await api.get('/staff/' + this.staffId + '/shifts')).data
        const allLeaves = (await api.get('/leave-requests')).data
        this.leaves = allLeaves.filter(leave => leave.staff.id === this.staffId)
        const allNotifications = (await api.get('/notifications')).data
        this.notifications = allNotifications
          .filter(notification => notification.staff.id === this.staffId)
          .reverse()   // cele mai noi primele
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    connect() {
      this.disconnect()
      const socket = new WebSocket(NOTIFICATIONS_SOCKET_URL + '?staffId=' + this.staffId)
      socket.onopen = () => {
        this.live = true
      }
      socket.onclose = () => {
        // Ignoram inchiderea unei conexiuni vechi (cand am schimbat angajatul)
        if (this.socket === socket) {
          this.live = false
        }
      }
      // Notificare noua -> o punem prima in lista, fara refresh
      socket.onmessage = (event) => {
        this.notifications.unshift(JSON.parse(event.data))
      }
      this.socket = socket
    },

    disconnect() {
      if (this.socket) {
        const oldSocket = this.socket
        this.socket = null
        this.live = false
        oldSocket.close()
      }
    },

    async requestLeave() {
      this.error = ''
      try {
        await api.post('/leave-requests', {
          staff: { id: this.staffId },
          startDate: this.leaveForm.startDate,
          endDate: this.leaveForm.endDate,
          reason: this.leaveForm.reason
        })
        this.leaveForm = { startDate: '', endDate: '', reason: '' }
        await this.loadEmployee()
      } catch (e) {
        this.error = errorMessage(e)
      }
    }
  }
}
</script>
