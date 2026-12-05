<template>
  <v-container class="login" style="max-width: 820px">
    <h1 class="text-h4 mb-2">Planificare ture – Spital</h1>
    <p class="mb-6 text-medium-emphasis">Alege cum intri în aplicație.</p>

    <v-row>
      <v-col cols="12" md="6">
        <v-card class="pa-6" height="100%">
          <h2 class="text-h6 mb-2">Manager</h2>
          <p class="mb-4">Generează și publică programul, aprobă cererile, administrează personalul.</p>
          <v-btn color="primary" @click="loginAsManager">Intră ca manager</v-btn>
        </v-card>
      </v-col>

      <v-col cols="12" md="6">
        <v-card class="pa-6" height="100%">
          <h2 class="text-h6 mb-2">Angajat</h2>
          <p class="mb-2">Turele tale, programul secției, cereri de concediu și de disponibilitate.</p>
          <v-autocomplete v-model="staffId" :items="staff" item-title="name" item-value="id" label="Numele tău" />
          <v-btn color="primary" :disabled="!staffId" @click="loginAsEmployee">Intră ca angajat</v-btn>
        </v-card>
      </v-col>
    </v-row>

    <v-alert v-if="error" type="error" class="mt-4">{{ error }}</v-alert>

    <!-- Login simplu, fara parola: rolurile sunt separate in interfata.
         Intr-o aplicatie reala ar urma autentificare pe server (ex. Spring Security). -->
  </v-container>
</template>

<script>
import api, { errorMessage } from '@/api'

export default {
  name: 'LoginView',

  // Anunta App.vue cine s-a logat
  emits: ['login'],

  data() {
    return {
      staff: [],
      staffId: null,
      error: ''
    }
  },

  async mounted() {
    try {
      // Angajatii dezactivati (plecati) nu se mai pot loga
      this.staff = (await api.get('/staff')).data.filter(person => person.active)
    } catch (e) {
      this.error = errorMessage(e)
    }
  },

  methods: {
    loginAsManager() {
      this.$emit('login', { role: 'MANAGER', name: 'Manager' })
    },

    loginAsEmployee() {
      const person = this.staff.find(s => s.id === this.staffId)
      this.$emit('login', {
        role: 'EMPLOYEE',
        name: person.name,
        staffId: person.id,
        departmentId: person.department.id
      })
    }
  }
}
</script>

<style scoped>
.login {
  margin-top: 60px;
}
</style>
