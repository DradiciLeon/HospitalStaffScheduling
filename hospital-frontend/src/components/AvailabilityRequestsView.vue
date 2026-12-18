<!-- [Disponibilitate] ecranul managerului: cererile "nu pot lucra", Aproba / Respinge (in cod: StaffConstraint) -->
<template>
  <v-container>
    <page-header title="Disponibilitate"
                 subtitle="Angajații spun când nu pot lucra. Doar cererile aprobate sunt respectate la generarea programului." />
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <v-row>
      <v-col cols="12" md="4">
        <v-select v-model="filterStatus" :items="statuses" label="Filtrează după status" clearable />
      </v-col>
    </v-row>

    <v-table>
      <thead>
        <tr>
          <th>Angajat</th>
          <th>Secție</th>
          <th>Când</th>
          <th>Tură</th>
          <th>Textul angajatului</th>
          <th>Status</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="request in filteredRequests" :key="request.id">
          <td>{{ request.staff.name }}</td>
          <td>{{ request.staff.department.name }}</td>
          <td>{{ describeDay(request) }}</td>
          <td>{{ request.shiftType ? request.shiftType.name : 'toată ziua' }}</td>
          <td>{{ request.description }}</td>
          <td>
            <v-chip :color="statusColor(request.status)" size="small">{{ statusLabel(request.status) }}</v-chip>
          </td>
          <td class="text-right">
            <template v-if="request.status === 'PENDING'">
              <v-btn size="small" variant="text" color="success" @click="decide(request, 'approve')">Aprobă</v-btn>
              <v-btn size="small" variant="text" color="warning" @click="decide(request, 'reject')">Respinge</v-btn>
            </template>
            <v-btn size="small" variant="text" color="error" @click="remove(request)">Șterge</v-btn>
          </td>
        </tr>
      </tbody>
    </v-table>
  </v-container>
</template>

<script>
import api, { errorMessage, describeDay, statusLabel, statusColor, STATUSES } from '@/api'

export default {
  name: 'AvailabilityRequestsView',

  data() {
    return {
      requests: [],
      statuses: STATUSES,
      // Implicit managerul vede ce are de decis
      filterStatus: 'PENDING',
      error: ''
    }
  },

  computed: {
    filteredRequests() {
      return this.requests.filter(r => !this.filterStatus || r.status === this.filterStatus)
    }
  },

  mounted() {
    this.load()
  },

  methods: {
    describeDay,
    statusLabel,
    statusColor,

    async load() {
      try {
        this.requests = (await api.get('/staff-constraints')).data
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    // action = "approve" sau "reject"; serverul trimite si notificarea angajatului
    async decide(request, action) {
      this.error = ''
      try {
        await api.put('/staff-constraints/' + request.id + '/' + action)
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async remove(request) {
      if (!window.confirm('Ștergi cererea?')) {
        return
      }
      this.error = ''
      try {
        await api.delete('/staff-constraints/' + request.id)
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    }
  }
}
</script>
