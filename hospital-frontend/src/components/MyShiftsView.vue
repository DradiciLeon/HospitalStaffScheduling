<!-- [Turele mele] ecranul angajatului: turele lui din programele publicate -->
<template>
  <v-container>
    <page-header title="Turele mele" subtitle="Turele tale din programele publicate de manager." />
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <v-switch v-model="onlyUpcoming" label="Doar turele viitoare" color="primary" hide-details class="mb-2" />

    <p v-if="visibleShifts.length === 0" class="text-medium-emphasis">Nu ai ture de afișat.</p>
    <v-table v-else density="compact">
      <thead>
        <tr>
          <th>Data</th>
          <th>Ziua</th>
          <th>Tura</th>
          <th>Interval</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="shift in visibleShifts" :key="shift.id">
          <td>{{ shift.workDate }}</td>
          <td>{{ weekDayName(shift.workDate) }}</td>
          <td>
            <v-chip size="small" variant="flat" :color="isNight(shift.shiftType) ? 'night' : 'day'">
              {{ shift.shiftType.name }}
            </v-chip>
          </td>
          <td>{{ shift.shiftType.startTime.substring(0, 5) }} – {{ shift.shiftType.endTime.substring(0, 5) }}</td>
        </tr>
      </tbody>
    </v-table>
  </v-container>
</template>

<script>
import api, { errorMessage } from '@/api'

const WEEK_DAY_NAMES = ['duminică', 'luni', 'marți', 'miercuri', 'joi', 'vineri', 'sâmbătă']

export default {
  name: 'MyShiftsView',

  props: {
    staffId: { type: Number, required: true }
  },

  data() {
    return {
      shifts: [],
      onlyUpcoming: true,
      error: ''
    }
  },

  computed: {
    visibleShifts() {
      if (!this.onlyUpcoming) {
        return this.shifts
      }
      // Datele vin ca text "2027-01-05"; comparate ca text, ordinea e aceeasi ca la date
      const today = new Date().toISOString().substring(0, 10)
      return this.shifts.filter(shift => shift.workDate >= today)
    }
  },

  async mounted() {
    try {
      this.shifts = (await api.get('/staff/' + this.staffId + '/shifts')).data
    } catch (e) {
      this.error = errorMessage(e)
    }
  },

  methods: {
    weekDayName(date) {
      return WEEK_DAY_NAMES[new Date(date).getDay()]
    },

    isNight(shiftType) {
      return shiftType.endTime < shiftType.startTime
    }
  }
}
</script>
