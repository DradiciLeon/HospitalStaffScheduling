<!-- [Secții] ecranul managerului: adauga / editeaza / sterge sectii (in cod: Department) -->
<template>
  <v-container>
    <page-header title="Secții" subtitle="Secțiile spitalului și numărul minim de oameni pe o tură." />
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <!-- Acelasi formular pentru adaugare si editare: daca form.id exista, editam -->
    <v-card class="mb-4 pa-4">
      <h3 class="text-subtitle-1 mb-2">{{ form.id ? 'Editează secția' : 'Secție nouă' }}</h3>
      <v-row>
        <v-col cols="12" md="5">
          <v-text-field v-model="form.name" label="Nume" />
        </v-col>
        <v-col cols="12" md="4">
          <v-text-field v-model.number="form.minStaffPerShift" type="number" label="Minim personal pe tură" />
        </v-col>
        <v-col cols="12" md="3" class="d-flex align-center">
          <v-btn color="primary" @click="save">Salvează</v-btn>
          <v-btn v-if="form.id" variant="text" @click="resetForm">Renunță</v-btn>
        </v-col>
      </v-row>
    </v-card>

    <v-table>
      <thead>
        <tr>
          <th>Nume</th>
          <th>Minim personal pe tură</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="department in departments" :key="department.id">
          <td>{{ department.name }}</td>
          <td>{{ department.minStaffPerShift }}</td>
          <td class="text-right">
            <v-btn size="small" variant="text" @click="edit(department)">Editează</v-btn>
            <v-btn size="small" variant="text" color="error" @click="remove(department)">Șterge</v-btn>
          </td>
        </tr>
      </tbody>
    </v-table>
  </v-container>
</template>

<script>
import api, { errorMessage } from '@/api'

export default {
  name: 'DepartmentsView',

  data() {
    return {
      departments: [],
      form: { id: null, name: '', minStaffPerShift: 1 },
      error: ''
    }
  },

  mounted() {
    this.load()
  },

  methods: {
    async load() {
      try {
        const response = await api.get('/departments')
        this.departments = response.data
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    async save() {
      this.error = ''
      const body = { name: this.form.name, minStaffPerShift: this.form.minStaffPerShift }
      try {
        if (this.form.id) {
          await api.put('/departments/' + this.form.id, body)
        } else {
          await api.post('/departments', body)
        }
        this.resetForm()
        await this.load()
      } catch (e) {
        this.error = errorMessage(e)
      }
    },

    edit(department) {
      // Copie, ca modificarile din formular sa nu schimbe tabelul inainte de "Salveaza"
      this.form = { ...department }
    },

    async remove(department) {
      if (!window.confirm('Ștergi secția ' + department.name + '?')) {
        return
      }
      this.error = ''
      try {
        await api.delete('/departments/' + department.id)
        await this.load()
      } catch (e) {
        // Ex: "Department still has staff" - serverul refuza stergerea
        this.error = errorMessage(e)
      }
    },

    resetForm() {
      this.form = { id: null, name: '', minStaffPerShift: 1 }
    }
  }
}
</script>
