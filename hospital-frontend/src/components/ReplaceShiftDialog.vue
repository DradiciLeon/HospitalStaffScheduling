<!-- [Program] fereastra Inlocuieste tura: colegii eligibili si butonul Inlocuieste -->
<template>
  <!-- Fereastra de inlocuire: se deschide cand managerul apasa o tura din grila -->
  <v-dialog :model-value="assignment !== null" max-width="520" @update:model-value="close">
    <v-card v-if="assignment" class="pa-4">
      <h3 class="text-h6 mb-1">Înlocuiește tura</h3>
      <p class="mb-4">
        <strong>{{ assignment.staff.name }}</strong> – {{ assignment.workDate }}, tura {{ assignment.shiftType.name }}
      </p>

      <v-alert v-if="error" type="error" class="mb-3">{{ error }}</v-alert>

      <p v-if="loading">Caut colegii disponibili...</p>
      <template v-else>
        <!-- Serverul trimite doar colegii care respecta regulile (concediu, odihna, ore, disponibilitate) -->
        <p v-if="candidates.length === 0" class="text-medium-emphasis">
          Niciun coleg nu poate prelua această tură fără să încalce regulile.
        </p>
        <v-radio-group v-else v-model="selectedStaffId" label="Cine preia tura?">
          <v-radio v-for="candidate in candidates" :key="candidate.id" :label="candidate.name" :value="candidate.id" />
        </v-radio-group>
        <p v-if="isPublished" class="text-medium-emphasis mb-2">
          Programul e publicat: ambii angajați vor primi notificare.
        </p>
      </template>

      <div class="d-flex justify-end">
        <v-btn variant="text" @click="close">Renunță</v-btn>
        <v-btn color="primary" :disabled="!selectedStaffId" :loading="saving" @click="replace">Înlocuiește</v-btn>
      </div>
    </v-card>
  </v-dialog>
</template>

<script>
import api, { errorMessage } from '@/api'

export default {
  name: 'ReplaceShiftDialog',

  props: {
    // Tura apasata in grila; null = fereastra inchisa
    assignment: { type: Object, default: null }
  },

  // "replaced" = tura s-a mutat (parintele reincarca grila); "close" = fereastra se inchide
  emits: ['replaced', 'close'],

  data() {
    return {
      candidates: [],
      selectedStaffId: null,
      loading: false,
      saving: false,
      error: ''
    }
  },

  computed: {
    isPublished() {
      return this.assignment && this.assignment.schedule.status === 'PUBLISHED'
    }
  },

  watch: {
    // De fiecare data cand se deschide pentru alta tura, cerem colegii disponibili
    assignment(value) {
      if (value) {
        this.loadCandidates()
      }
    }
  },

  methods: {
    async loadCandidates() {
      this.candidates = []
      this.selectedStaffId = null
      this.error = ''
      this.loading = true
      try {
        this.candidates = (await api.get('/shift-assignments/' + this.assignment.id + '/candidates')).data
      } catch (e) {
        this.error = errorMessage(e)
      } finally {
        this.loading = false
      }
    },

    async replace() {
      this.error = ''
      this.saving = true
      try {
        await api.put('/shift-assignments/' + this.assignment.id + '/replace', { staffId: this.selectedStaffId })
        this.$emit('replaced')
      } catch (e) {
        this.error = errorMessage(e)
      } finally {
        this.saving = false
      }
    },

    close() {
      this.$emit('close')
    }
  }
}
</script>
