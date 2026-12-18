<!-- [Program] [AI] chatul AI de sub grila: intrebari despre program -->
<template>
  <v-card class="pa-4">
    <h3 class="text-h6 mb-1">Întreabă AI-ul despre acest program</h3>
    <p class="text-medium-emphasis mb-3">
      Răspunsurile se bazează doar pe datele programului, calculate de server.
    </p>

    <!-- Exemple: un click completeaza intrebarea -->
    <div class="mb-3">
      <v-chip v-for="example in examples" :key="example" class="mr-2 mb-2" size="small" @click="question = example">
        {{ example }}
      </v-chip>
    </div>

    <div v-for="(message, index) in messages" :key="index" class="mb-3">
      <div><strong>Tu:</strong> {{ message.question }}</div>
      <div><strong>AI:</strong> {{ message.answer }}</div>
    </div>

    <v-alert v-if="error" type="error" class="mb-3">{{ error }}</v-alert>

    <div class="d-flex align-center">
      <v-text-field v-model="question" label="Întrebarea ta" hide-details class="mr-2" @keyup.enter="ask" />
      <v-btn color="primary" :loading="asking" @click="ask">Întreabă</v-btn>
    </div>
  </v-card>
</template>

<script>
import api, { errorMessage } from '@/api'

export default {
  name: 'ScheduleChat',

  // Primeste id-ul programului de la ScheduleView
  props: {
    scheduleId: { type: Number, required: true }
  },

  data() {
    return {
      question: '',
      messages: [],
      asking: false,
      error: '',
      examples: [
        'Sunt locuri neacoperite?',
        'Cine are cele mai multe ture de noapte?',
        'Cine lucrează pe 24 noaptea?'
      ]
    }
  },

  watch: {
    // Alt program selectat -> conversatie noua
    scheduleId() {
      this.messages = []
    }
  },

  methods: {
    async ask() {
      if (!this.question.trim()) {
        return
      }
      this.error = ''
      this.asking = true
      try {
        const response = await api.post('/ai/schedules/' + this.scheduleId + '/ask', { question: this.question })
        this.messages.push({ question: this.question, answer: response.data.answer })
        this.question = ''
      } catch (e) {
        this.error = errorMessage(e)
      } finally {
        this.asking = false
      }
    }
  }
}
</script>
