<!-- [Concedii] ecranul managerului: concediile, Aproba / Respinge (in cod: LeaveRequest) -->
<template>
  <v-container>
    <page-header title="Concedii"
                 subtitle="Cererile de concediu. Concediile aprobate sunt respectate la generarea programului." />
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <v-card class="mb-4 pa-4">
      <h3 class="text-subtitle-1 mb-2">Cerere nouă</h3>
      <v-row>
        <v-col cols="12" md="3">
          <v-autocomplete v-model="form.staffId" :items="staff" item-title="name" item-value="id" label="Angajat" />
        </v-col>
        <v-col cols="6" md="2">
          <v-text-field v-model="form.startDate" type="date" label="De la" />
        </v-col>
        <v-col cols="6" md="2">
          <v-text-field v-model="form.endDate" type="date" label="Până la" />
        </v-col>
        <v-col cols="12" md="3">
          <v-text-field v-model="form.reason" label="Motiv" />
        </v-col>
        <v-col cols="12" md="2" class="d-flex align-center">
          <v-btn color="primary" @click="create">Trimite</v-btn>
        </v-col>
      </v-row>
    </v-card>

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
          <th>Perioadă</th>
          <th>Motiv</th>
          <th>Status</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="leave in filteredLeaves" :key="leave.id">
          <td>{{ leave.staff.name }}</td>
          <td>{{ leave.staff.department.name }}</td>
          <td>{{ leave.startDate }} – {{ leave.endDate }}</td>
          <td>{{ leave.reason }}</td>
          <td>
            <v-chip :color="statusColor(leave.status)" size="small">{{ statusLabel(leave.status) }}</v-chip>
          </td>
          <td class="text-right">
            <!-- Doar cererile in asteptare pot fi aprobate sau respinse -->
            <template v-if="leave.status === 'PENDING'">
              <v-btn size="small" variant="text" color="success" @click="decide(leave, 'approve')">Aprobă</v-btn>
              <v-btn size="small" variant="text" color="warning" @click="decide(leave, 'reject')">Respinge</v-btn>
            </template>
            <v-btn size="small" variant="text" color="error" @click="remove(leave)">Șterge</v-btn>
          </td>
        </tr>
      </tbody>
    </v-table>
  </v-container>
</template>

<script>
import api, { errorMessage } from '@/api'

export default {
  name: 'LeaveRequestsView',

  data() {
    return {
      leaves: [],
      staff: [],
      filterStatus: null,
      statuses: [
        { title: 'În așteptare', value: 'PENDING' },
        { title: 'Aprobat', value: 'APPROVED' },
        { title: 'Respins', value: 'REJECTED' }
      ],
      form: { staffId: null, startDate: '', endDate: '', reason: '' },
      error: ''
    }
  },

  computed: {
    filteredLeaves() {
      return this.leaves.filter(leave => !this.filterStatus || leave.status === this.filterStatus)
    }
  },

  mounted() {
    this.load()
  },

  methods: {
    statusLabel(status) {
      return this.statuses.find(s => s.value === status).title
    },

    statusColor(status) {
      if (status === 'APPROVED') return 'success'
      if (status === 'REJECTED') return 'error'
      return 'warning'
    },

    async load() {
      try {
        this.leaves = (await api.get('/leave-requests')).data
        this.staff = (await api.get('/staff')).data
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async create() {
      this.error = ''
      const body = {
        staff: { id: this.form.staffId },
        startDate: this.form.startDate,
        endDate: this.form.endDate,
        reason: this.form.reason
      }
      try {
        await api.post('/leave-requests', body)
        this.form = { staffId: null, startDate: '', endDate: '', reason: '' }
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    // action = "approve" sau "reject"; serverul trimite si notificarea angajatului
    async decide(leave, action) {
      this.error = ''
      try {
        await api.put('/leave-requests/' + leave.id + '/' + action)
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async remove(leave) {
      if (!window.confirm('Ștergi cererea de concediu?')) {
        return
      }
      this.error = ''
      try {
        await api.delete('/leave-requests/' + leave.id)
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    }
  }
}
</script>
