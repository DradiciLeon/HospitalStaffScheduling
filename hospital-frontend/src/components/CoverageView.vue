<!-- [Ture și necesar] ecranul managerului: tipurile de tura (ShiftType) si necesarul pe ture (CoverageRequirement) -->
<template>
  <v-container>
    <page-header title="Ture și necesar"
                 subtitle="Intervalele turelor și câți medici și asistenți trebuie pe fiecare tură, în fiecare secție." />
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <!-- Partea 1: tipurile de tura (ex. ZI 07:00-19:00) -->
    <h2 class="section-title">Tipuri de tură</h2>
    <v-card class="mb-4 pa-4">
      <v-row>
        <v-col cols="12" md="4">
          <v-text-field v-model="shiftForm.name" label="Nume (ex. ZI)" />
        </v-col>
        <v-col cols="6" md="3">
          <v-text-field v-model="shiftForm.startTime" type="time" label="Început" />
        </v-col>
        <v-col cols="6" md="3">
          <v-text-field v-model="shiftForm.endTime" type="time" label="Sfârșit" />
        </v-col>
        <v-col cols="12" md="2" class="d-flex align-center">
          <v-btn color="primary" @click="addShiftType">Adaugă</v-btn>
        </v-col>
      </v-row>
    </v-card>

    <v-table class="mb-8">
      <thead>
        <tr>
          <th>Nume</th>
          <th>Interval</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="shiftType in shiftTypes" :key="shiftType.id">
          <td>{{ shiftType.name }}</td>
          <td>{{ shortTime(shiftType.startTime) }} – {{ shortTime(shiftType.endTime) }}</td>
          <td class="text-right">
            <v-btn size="small" variant="text" color="error" @click="removeShiftType(shiftType)">Șterge</v-btn>
          </td>
        </tr>
      </tbody>
    </v-table>

    <!-- Partea 2: cati oameni trebuie pe fiecare tura, in fiecare sectie -->
    <h2 class="section-title">Necesar de personal pe tură</h2>
    <v-card class="mb-4 pa-4">
      <h3 class="text-subtitle-1 mb-2">{{ requirementForm.id ? 'Editează cerința' : 'Cerință nouă' }}</h3>
      <v-row>
        <v-col cols="12" md="3">
          <v-select v-model="requirementForm.departmentId" :items="departments" item-title="name" item-value="id" label="Secție" />
        </v-col>
        <v-col cols="12" md="3">
          <v-select v-model="requirementForm.shiftTypeId" :items="shiftTypes" item-title="name" item-value="id" label="Tură" />
        </v-col>
        <v-col cols="12" md="2">
          <v-select v-model="requirementForm.role" :items="roles" label="Rol" />
        </v-col>
        <v-col cols="12" md="2">
          <v-text-field v-model.number="requirementForm.requiredCount" type="number" label="Număr persoane" />
        </v-col>
        <v-col cols="12" md="2" class="d-flex align-center">
          <v-btn color="primary" @click="saveRequirement">Salvează</v-btn>
          <v-btn v-if="requirementForm.id" variant="text" @click="resetRequirementForm">Renunță</v-btn>
        </v-col>
      </v-row>
    </v-card>

    <v-table>
      <thead>
        <tr>
          <th>Secție</th>
          <th>Tură</th>
          <th>Rol</th>
          <th>Număr persoane</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="requirement in requirements" :key="requirement.id">
          <td>{{ requirement.department.name }}</td>
          <td>{{ requirement.shiftType.name }}</td>
          <td>{{ roleLabel(requirement.role) }}</td>
          <td>{{ requirement.requiredCount }}</td>
          <td class="text-right">
            <v-btn size="small" variant="text" @click="editRequirement(requirement)">Editează</v-btn>
            <v-btn size="small" variant="text" color="error" @click="removeRequirement(requirement)">Șterge</v-btn>
          </td>
        </tr>
      </tbody>
    </v-table>
  </v-container>
</template>

<script>
import api, { errorMessage, roleLabel, ROLES } from '@/api'

export default {
  name: 'CoverageView',

  data() {
    return {
      shiftTypes: [],
      requirements: [],
      departments: [],
      roles: ROLES,
      shiftForm: { name: '', startTime: '07:00', endTime: '19:00' },
      requirementForm: this.emptyRequirementForm(),
      error: ''
    }
  },

  mounted() {
    this.load()
  },

  methods: {
    roleLabel,

    // "07:00:00" -> "07:00"
    shortTime(time) {
      return time.substring(0, 5)
    },

    emptyRequirementForm() {
      return { id: null, departmentId: null, shiftTypeId: null, role: 'NURSE', requiredCount: 1 }
    },

    async load() {
      try {
        this.shiftTypes = (await api.get('/shift-types')).data
        this.requirements = (await api.get('/coverage-requirements')).data
        this.departments = (await api.get('/departments')).data
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async addShiftType() {
      this.error = ''
      try {
        await api.post('/shift-types', this.shiftForm)
        this.shiftForm = { name: '', startTime: '07:00', endTime: '19:00' }
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async removeShiftType(shiftType) {
      if (!window.confirm('Ștergi tura ' + shiftType.name + '?')) {
        return
      }
      this.error = ''
      try {
        await api.delete('/shift-types/' + shiftType.id)
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async saveRequirement() {
      this.error = ''
      const body = {
        department: { id: this.requirementForm.departmentId },
        shiftType: { id: this.requirementForm.shiftTypeId },
        role: this.requirementForm.role,
        requiredCount: this.requirementForm.requiredCount
      }
      try {
        if (this.requirementForm.id) {
          await api.put('/coverage-requirements/' + this.requirementForm.id, body)
        } else {
          await api.post('/coverage-requirements', body)
        }
        this.resetRequirementForm()
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    editRequirement(requirement) {
      this.requirementForm = {
        id: requirement.id,
        departmentId: requirement.department.id,
        shiftTypeId: requirement.shiftType.id,
        role: requirement.role,
        requiredCount: requirement.requiredCount
      }
    },

    async removeRequirement(requirement) {
      if (!window.confirm('Ștergi această cerință?')) {
        return
      }
      this.error = ''
      try {
        await api.delete('/coverage-requirements/' + requirement.id)
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    resetRequirementForm() {
      this.requirementForm = this.emptyRequirementForm()
    }
  }
}
</script>
