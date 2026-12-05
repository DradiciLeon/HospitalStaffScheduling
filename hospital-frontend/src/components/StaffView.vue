<template>
  <v-container>
    <h2 class="text-h5 mb-4">Angajați</h2>
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <v-card class="mb-4 pa-4">
      <h3 class="text-subtitle-1 mb-2">{{ form.id ? 'Editează angajatul' : 'Angajat nou' }}</h3>
      <v-row>
        <v-col cols="12" md="4">
          <v-text-field v-model="form.name" label="Nume" />
        </v-col>
        <v-col cols="12" md="2">
          <v-select v-model="form.role" :items="roles" label="Rol" />
        </v-col>
        <v-col cols="12" md="2">
          <v-text-field v-model.number="form.maxHoursPerWeek" type="number" label="Ore max / săpt." />
        </v-col>
        <v-col cols="12" md="2">
          <v-select v-model="form.departmentId" :items="departments" item-title="name" item-value="id" label="Secție" />
        </v-col>
        <v-col cols="12" md="2" class="d-flex align-center">
          <v-btn color="primary" @click="save">Salvează</v-btn>
          <v-btn v-if="form.id" variant="text" @click="resetForm">Renunță</v-btn>
        </v-col>
      </v-row>
    </v-card>

    <!-- Filtre: lista se filtreaza in browser, fara cereri noi la server -->
    <v-row>
      <v-col cols="12" md="4">
        <v-select v-model="filterDepartmentId" :items="departments" item-title="name" item-value="id"
                  label="Filtrează după secție" clearable />
      </v-col>
      <v-col cols="12" md="4">
        <v-select v-model="filterRole" :items="roles" label="Filtrează după rol" clearable />
      </v-col>
      <v-col cols="12" md="4" class="d-flex align-center">
        {{ filteredStaff.length }} angajați
      </v-col>
    </v-row>

    <v-table>
      <thead>
        <tr>
          <th>Nume</th>
          <th>Rol</th>
          <th>Secție</th>
          <th>Ore max / săpt.</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="person in filteredStaff" :key="person.id">
          <td>{{ person.name }}</td>
          <td>{{ roleLabel(person.role) }}</td>
          <td>{{ person.department.name }}</td>
          <td>{{ person.maxHoursPerWeek }}</td>
          <td class="text-right">
            <v-btn size="small" variant="text" @click="edit(person)">Editează</v-btn>
            <v-btn size="small" variant="text" color="error" @click="remove(person)">Șterge</v-btn>
          </td>
        </tr>
      </tbody>
    </v-table>
  </v-container>
</template>

<script>
import api, { errorMessage, roleLabel, ROLES } from '@/api'

export default {
  name: 'StaffView',

  data() {
    return {
      staff: [],
      departments: [],
      roles: ROLES,
      filterDepartmentId: null,
      filterRole: null,
      form: this.emptyForm(),
      error: ''
    }
  },

  computed: {
    // Se recalculeaza automat cand se schimba lista sau un filtru
    filteredStaff() {
      return this.staff.filter(person =>
        (!this.filterDepartmentId || person.department.id === this.filterDepartmentId) &&
        (!this.filterRole || person.role === this.filterRole))
    }
  },

  mounted() {
    this.load()
  },

  methods: {
    roleLabel,

    emptyForm() {
      return { id: null, name: '', role: 'NURSE', maxHoursPerWeek: 40, departmentId: null }
    },

    async load() {
      try {
        this.staff = (await api.get('/staff')).data
        this.departments = (await api.get('/departments')).data
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async save() {
      this.error = ''
      // Serverul vrea secția ca obiect cu id: { "department": { "id": 1 } }
      const body = {
        name: this.form.name,
        role: this.form.role,
        maxHoursPerWeek: this.form.maxHoursPerWeek,
        department: { id: this.form.departmentId }
      }
      try {
        if (this.form.id) {
          await api.put('/staff/' + this.form.id, body)
        } else {
          await api.post('/staff', body)
        }
        this.resetForm()
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    edit(person) {
      this.form = {
        id: person.id,
        name: person.name,
        role: person.role,
        maxHoursPerWeek: person.maxHoursPerWeek,
        departmentId: person.department.id
      }
    },

    async remove(person) {
      if (!window.confirm('Ștergi angajatul ' + person.name + '?')) {
        return
      }
      this.error = ''
      try {
        await api.delete('/staff/' + person.id)
        await this.load()
      } catch (e) {
        // Ex: angajatul are ture sau concedii - serverul raspunde cu 409
        this.error = errorMessage(e)
      }
    },

    resetForm() {
      this.form = this.emptyForm()
    }
  }
}
</script>
