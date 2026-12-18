<!-- [Notificări] clopotelul angajatului: lista de notificari si conexiunea live (WebSocket) -->
<template>
  <!-- Clopotel in bara de sus: numarul arata notificarile primite live de la deschiderea aplicatiei -->
  <v-menu :close-on-content-click="false" @update:model-value="onMenuToggle">
    <template #activator="{ props }">
      <v-btn icon v-bind="props">
        <v-badge :model-value="unread > 0" :content="unread" color="error">
          <v-icon>mdi-bell</v-icon>
        </v-badge>
      </v-btn>
    </template>

    <v-card width="380" class="pa-3">
      <div class="d-flex align-center mb-2">
        <strong class="mr-2">Notificări</strong>
        <v-chip :color="live ? 'success' : 'grey'" size="x-small">{{ live ? 'live' : 'deconectat' }}</v-chip>
      </div>
      <p v-if="notifications.length === 0" class="text-medium-emphasis">Nicio notificare.</p>
      <div v-for="notification in notifications" :key="notification.id" class="mb-2">
        <small class="text-medium-emphasis">{{ formatDateTime(notification.createdAt) }}</small><br>
        {{ notification.message }}
      </div>
    </v-card>
  </v-menu>
</template>

<script>
import api, { NOTIFICATIONS_SOCKET_URL } from '@/api'

export default {
  name: 'NotificationBell',

  props: {
    staffId: { type: Number, required: true }
  },

  data() {
    return {
      notifications: [],
      unread: 0,
      socket: null,
      live: false
    }
  },

  async mounted() {
    // Notificarile vechi, din baza de date
    try {
      const all = (await api.get('/notifications')).data
      this.notifications = all.filter(n => n.staff.id === this.staffId).reverse()   // cele mai noi primele
    } catch (e) {
      // Daca serverul nu raspunde, clopotelul ramane gol; restul aplicatiei arata eroarea
    }
    this.connect()
  },

  // La logout (cand clopotelul dispare) inchidem conexiunea live
  beforeUnmount() {
    if (this.socket) {
      this.socket.close()
    }
  },

  methods: {
    connect() {
      this.socket = new WebSocket(NOTIFICATIONS_SOCKET_URL + '?staffId=' + this.staffId)
      this.socket.onopen = () => {
        this.live = true
      }
      this.socket.onclose = () => {
        this.live = false
      }
      // Notificare noua -> prima in lista si crestem numarul de pe clopotel
      this.socket.onmessage = (event) => {
        this.notifications.unshift(JSON.parse(event.data))
        this.unread++
      }
    },

    // La deschiderea listei consideram notificarile citite
    onMenuToggle(open) {
      if (open) {
        this.unread = 0
      }
    },

    // "2026-12-05T06:48:03.123" -> "2026-12-05 06:48"
    formatDateTime(value) {
      return value.replace('T', ' ').substring(0, 16)
    }
  }
}
</script>
