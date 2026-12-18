<!-- [Intrare] ecranul de intrare: manager sau angajat (lista angajatilor activi) -->
<template>
  <div class="login">
    <!-- Stanga: identitatea aplicatiei si un "program" de spital care se completeaza la deschidere -->
    <section class="intro">
      <div class="wordmark">
        <span class="mark" aria-hidden="true"></span>
        Gardă
      </div>
      <p class="tagline">Programul de ture al secției, construit în câteva secunde și respectând regulile.</p>

      <div class="roster" aria-hidden="true">
        <span v-for="(cell, index) in roster" :key="index" class="cell" :class="cell"
              :style="{ animationDelay: (index * 14) + 'ms' }"></span>
      </div>

      <div class="legend">
        <span><i class="swatch day"></i>Zi, 07–19</span>
        <span><i class="swatch night"></i>Noapte, 19–07</span>
      </div>
    </section>

    <!-- Dreapta: alegerea rolului -->
    <section class="choose">
      <h1 class="choose-title">Intră în aplicație</h1>

      <div class="option">
        <h2>Sunt manager</h2>
        <p>Generez și public programul, aprob cererile, administrez personalul.</p>
        <v-btn color="primary" size="large" @click="loginAsManager">Intră ca manager</v-btn>
      </div>

      <div class="option">
        <h2>Sunt angajat</h2>
        <p>Îmi văd turele și programul secției, cer concediu și spun când nu pot lucra.</p>
        <v-autocomplete v-model="staffId" :items="staff" item-title="name" item-value="id" label="Numele tău" />
        <v-btn color="primary" size="large" :disabled="!staffId" @click="loginAsEmployee">Intră ca angajat</v-btn>
      </div>

      <v-alert v-if="error" type="error" class="mt-4">{{ error }}</v-alert>
    </section>

    <!-- Login simplu, fara parola: rolurile sunt separate in interfata.
         Intr-o aplicatie reala ar urma autentificare pe server (ex. Spring Security). -->
  </div>
</template>

<script>
import api, { errorMessage } from '@/api'

const COLUMNS = 14
const ROWS = 8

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

  computed: {
    // Un model fix de ture (doua saptamani x 8 oameni), doar pentru decor:
    // fiecare rand e "decalat", ca turele sa para impartite intre oameni
    roster() {
      const cells = []
      for (let row = 0; row < ROWS; row++) {
        for (let column = 0; column < COLUMNS; column++) {
          const position = (column + row * 3) % 5
          cells.push(position === 0 || position === 1 ? 'day' : position === 3 ? 'night' : 'free')
        }
      }
      return cells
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
        departmentId: person.department.id,
        departmentName: person.department.name
      })
    }
  }
}
</script>

<style scoped>
.login {
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  min-height: 100vh;
}

.intro {
  background: var(--ink);
  color: #fff;
  padding: 64px 56px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.wordmark {
  display: flex;
  align-items: center;
  gap: 18px;
  font-size: clamp(3.5rem, 7vw, 5.5rem);
  font-weight: 700;
  letter-spacing: -0.035em;
  line-height: 1;
}

.mark {
  width: 0.62em;
  height: 0.62em;
  border-radius: 50%;
  background: linear-gradient(90deg, var(--day) 50%, #5E6BB5 50%);
}

.tagline {
  margin: 20px 0 40px;
  max-width: 34ch;
  font-size: 1.15rem;
  line-height: 1.5;
  opacity: 0.85;
}

/* "Programul" decorativ: celule care apar pe rand, o singura data, la deschidere */
.roster {
  display: grid;
  grid-template-columns: repeat(14, 1fr);
  gap: 5px;
  max-width: 520px;
}

.cell {
  aspect-ratio: 1;
  border-radius: 4px;
  animation: appear 0.35s ease-out both;
}

.cell.day {
  background: var(--day);
}

.cell.night {
  background: #5E6BB5;
}

.cell.free {
  background: rgba(255, 255, 255, 0.07);
}

@keyframes appear {
  from {
    opacity: 0;
    transform: scale(0.6);
  }
}

@media (prefers-reduced-motion: reduce) {
  .cell {
    animation: none;
  }
}

.legend {
  display: flex;
  gap: 24px;
  margin-top: 18px;
  font-size: 0.9rem;
  opacity: 0.8;
}

.swatch {
  display: inline-block;
  width: 12px;
  height: 12px;
  border-radius: 3px;
  margin-right: 8px;
  vertical-align: -1px;
}

.swatch.day {
  background: var(--day);
}

.swatch.night {
  background: #5E6BB5;
}

.choose {
  padding: 64px 56px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  max-width: 560px;
}

.choose-title {
  font-size: 1.6rem;
  font-weight: 700;
  margin-bottom: 28px;
}

.option {
  padding: 24px 0;
  border-top: 1px solid var(--line);
}

.option h2 {
  font-size: 1.15rem;
  font-weight: 700;
}

.option p {
  margin: 6px 0 16px;
  color: var(--muted);
  line-height: 1.5;
}

/* Pe telefon: cele doua parti una sub alta */
@media (max-width: 900px) {
  .login {
    grid-template-columns: 1fr;
  }

  .intro,
  .choose {
    padding: 40px 24px;
  }
}
</style>
