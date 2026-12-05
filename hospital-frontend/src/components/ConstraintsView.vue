<template>
  <v-container>
    <h2 class="text-h5 mb-2">Constrângeri în limbaj natural</h2>
    <p class="mb-4 text-medium-emphasis">
      Scrie cine nu poate lucra și când. AI-ul propune o regulă, iar tu o verifici înainte de salvare.
      Algoritmul o respectă la următoarea generare a programului.
    </p>
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <v-card class="mb-4 pa-4">
      <v-textarea v-model="text" label="Ex: Andreea Sandu nu poate lucra lunea noaptea" rows="2" auto-grow />
      <v-btn color="primary" :loading="analyzing" @click="analyze">Analizează cu AI</v-btn>
    </v-card>

    <!-- Propunerea AI-ului: nu e salvata pana nu apasa managerul "Salveaza" -->
    <v-card v-if="proposal" class="mb-6 pa-4" color="blue-lighten-5">
      <h3 class="text-subtitle-1 mb-2">Propunerea AI – verifică înainte de salvare</h3>
      <div><strong>Angajat:</strong> {{ proposal.staff.name }} ({{ proposal.staff.department.name }})</div>
      <div><strong>Când:</strong> {{ describeDay(proposal) }}</div>
      <div><strong>Tură:</strong> {{ proposal.shiftType ? proposal.shiftType.name : 'toată ziua' }}</div>
      <div class="mt-3">
        <v-btn color="success" class="mr-2" @click="saveProposal">Salvează</v-btn>
        <v-btn variant="text" @click="proposal = null">Renunță</v-btn>
      </div>
    </v-card>

    <h3 class="text-h6 mb-2">Constrângeri salvate</h3>
    <v-table>
      <thead>
        <tr>
          <th>Angajat</th>
          <th>Când</th>
          <th>Tură</th>
          <th>Text original</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="constraint in constraints" :key="constraint.id">
          <td>{{ constraint.staff.name }}</td>
          <td>{{ describeDay(constraint) }}</td>
          <td>{{ constraint.shiftType ? constraint.shiftType.name : 'toată ziua' }}</td>
          <td>{{ constraint.description }}</td>
          <td class="text-right">
            <v-btn size="small" variant="text" color="error" @click="remove(constraint)">Șterge</v-btn>
          </td>
        </tr>
      </tbody>
    </v-table>
  </v-container>
</template>

<script>
import api, { errorMessage, WEEK_DAYS } from '@/api'

export default {
  name: 'ConstraintsView',

  data() {
    return {
      text: '',
      proposal: null,
      analyzing: false,
      constraints: [],
      error: ''
    }
  },

  mounted() {
    this.load()
  },

  methods: {
    // "in fiecare luni" sau o data anume
    describeDay(constraint) {
      if (constraint.dayOfWeek) {
        return 'în fiecare ' + WEEK_DAYS[constraint.dayOfWeek]
      }
      return constraint.specificDate
    },

    async load() {
      try {
        this.constraints = (await api.get('/staff-constraints')).data
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async analyze() {
      this.error = ''
      this.proposal = null
      this.analyzing = true
      try {
        const response = await api.post('/ai/parse-constraint', { text: this.text })
        this.proposal = response.data
      } catch (e) {
        this.error = errorMessage(e)
      } finally {
        this.analyzing = false
      }
    },

    async saveProposal() {
      this.error = ''
      try {
        // Trimitem propunerea exact cum a venit de la AI
        await api.post('/staff-constraints', this.proposal)
        this.proposal = null
        this.text = ''
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async remove(constraint) {
      if (!window.confirm('Ștergi constrângerea?')) {
        return
      }
      this.error = ''
      try {
        await api.delete('/staff-constraints/' + constraint.id)
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    }
  }
}
</script>
