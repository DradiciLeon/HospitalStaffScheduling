<!-- [Cererile mele] [Disponibilitate] [Concedii] [AI] ecranul angajatului: trimite cereri de disponibilitate (cu AI) si de concediu -->
<template>
  <v-container>
    <page-header title="Cererile mele"
                 subtitle="Spune când nu poți lucra sau cere concediu. Răspunsul managerului apare aici și în notificări." />
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <v-row>
      <!-- Disponibilitate: cand NU poate lucra angajatul -->
      <v-col cols="12" md="7">
        <v-card class="pa-4 mb-4">
          <h3 class="text-h6 mb-1">Disponibilitate</h3>
          <p class="text-medium-emphasis mb-3">
            Spune când nu poți lucra. Poți scrie liber și apăsa „Completează automat”: AI-ul completează
            câmpurile de mai jos, iar tu verifici înainte să trimiți.
          </p>

          <v-textarea v-model="form.description" label="Ex: Nu pot lucra lunea noaptea, am copil mic" rows="2" auto-grow />
          <v-btn variant="tonal" class="mb-4" :loading="analyzing" @click="fillWithAi">Completează automat (AI)</v-btn>

          <v-radio-group v-model="form.dayType" inline hide-details class="mb-2">
            <v-radio label="În fiecare săptămână" value="WEEKLY" />
            <v-radio label="O dată anume" value="DATE" />
          </v-radio-group>
          <v-row>
            <v-col cols="12" md="6">
              <v-select v-if="form.dayType === 'WEEKLY'" v-model="form.dayOfWeek" :items="weekDays" label="Ziua" />
              <v-text-field v-else v-model="form.specificDate" type="date" label="Data" />
            </v-col>
            <v-col cols="12" md="6">
              <!-- 0 = toata ziua (Vuetify trateaza null ca "nimic selectat") -->
              <v-select v-model="form.shiftTypeId" :items="shiftOptions" label="Tura" />
            </v-col>
          </v-row>
          <v-btn color="primary" @click="sendAvailability">Trimite cererea</v-btn>
        </v-card>

        <h4 class="text-subtitle-1 mb-2">Cererile mele de disponibilitate</h4>
        <p v-if="availability.length === 0" class="text-medium-emphasis">Nicio cerere.</p>
        <div v-for="request in availability" :key="request.id" class="d-flex align-center mb-2">
          <v-chip :color="statusColor(request.status)" size="small" class="mr-2">{{ statusLabel(request.status) }}</v-chip>
          {{ describeDay(request) }}, {{ request.shiftType ? 'tura ' + request.shiftType.name : 'toată ziua' }}
          <v-btn v-if="request.status === 'PENDING'" size="x-small" variant="text" color="error" class="ml-2"
                 @click="removeAvailability(request)">Anulează</v-btn>
        </div>
      </v-col>

      <!-- Concediu -->
      <v-col cols="12" md="5">
        <v-card class="pa-4 mb-4">
          <h3 class="text-h6 mb-3">Concediu</h3>
          <v-text-field v-model="leaveForm.startDate" type="date" label="De la" />
          <v-text-field v-model="leaveForm.endDate" type="date" label="Până la" />
          <v-text-field v-model="leaveForm.reason" label="Motiv" />
          <v-btn color="primary" @click="requestLeave">Trimite cererea</v-btn>
        </v-card>

        <h4 class="text-subtitle-1 mb-2">Cererile mele de concediu</h4>
        <p v-if="leaves.length === 0" class="text-medium-emphasis">Nicio cerere.</p>
        <div v-for="leave in leaves" :key="leave.id" class="mb-2">
          <v-chip :color="statusColor(leave.status)" size="small" class="mr-2">{{ statusLabel(leave.status) }}</v-chip>
          {{ leave.startDate }} – {{ leave.endDate }}
        </div>
      </v-col>
    </v-row>
  </v-container>
</template>

<script>
import api, { errorMessage, describeDay, statusLabel, statusColor, WEEK_DAYS } from '@/api'

export default {
  name: 'MyRequestsView',

  props: {
    staffId: { type: Number, required: true }
  },

  data() {
    return {
      availability: [],
      leaves: [],
      shiftTypes: [],
      // Lista pentru selectul de zi: { title: 'luni', value: 'MONDAY' }, ...
      weekDays: Object.entries(WEEK_DAYS).map(([value, title]) => ({ title, value })),
      form: this.emptyForm(),
      leaveForm: { startDate: '', endDate: '', reason: '' },
      analyzing: false,
      error: ''
    }
  },

  computed: {
    shiftOptions() {
      const options = this.shiftTypes.map(shiftType => ({ title: shiftType.name, value: shiftType.id }))
      return [{ title: 'Toată ziua', value: 0 }, ...options]
    }
  },

  mounted() {
    this.load()
  },

  methods: {
    describeDay,
    statusLabel,
    statusColor,

    emptyForm() {
      return { description: '', dayType: 'WEEKLY', dayOfWeek: 'MONDAY', specificDate: '', shiftTypeId: 0 }
    },

    async load() {
      try {
        const allAvailability = (await api.get('/staff-constraints')).data
        this.availability = allAvailability.filter(r => r.staff.id === this.staffId)
        const allLeaves = (await api.get('/leave-requests')).data
        this.leaves = allLeaves.filter(l => l.staff.id === this.staffId)
        this.shiftTypes = (await api.get('/shift-types')).data
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    // AI-ul citeste fraza si completeaza campurile; nu trimite nimic singur
    async fillWithAi() {
      this.error = ''
      this.analyzing = true
      try {
        const response = await api.post('/ai/parse-constraint', {
          text: this.form.description,
          staffId: this.staffId
        })
        const proposal = response.data
        this.form.dayType = proposal.dayOfWeek ? 'WEEKLY' : 'DATE'
        this.form.dayOfWeek = proposal.dayOfWeek || 'MONDAY'
        this.form.specificDate = proposal.specificDate || ''
        this.form.shiftTypeId = proposal.shiftType ? proposal.shiftType.id : 0
      } catch (e) {
        this.error = errorMessage(e)
      } finally {
        this.analyzing = false
      }
    },

    async sendAvailability() {
      this.error = ''
      const weekly = this.form.dayType === 'WEEKLY'
      const body = {
        staff: { id: this.staffId },
        dayOfWeek: weekly ? this.form.dayOfWeek : null,
        specificDate: weekly ? null : this.form.specificDate,
        shiftType: this.form.shiftTypeId ? { id: this.form.shiftTypeId } : null,
        description: this.form.description
      }
      try {
        await api.post('/staff-constraints', body)
        this.form = this.emptyForm()
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async removeAvailability(request) {
      if (!window.confirm('Anulezi cererea?')) {
        return
      }
      this.error = ''
      try {
        await api.delete('/staff-constraints/' + request.id)
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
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
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    }
  }
}
</script>
