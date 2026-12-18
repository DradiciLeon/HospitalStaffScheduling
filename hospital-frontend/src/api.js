// [Comun] adresa serverului (axios) si textele comune: roluri, luni, zile, statusuri
import axios from 'axios'

// Un singur loc cu adresa serverului Spring Boot. Toate ecranele folosesc obiectul "api",
// deci daca serverul se muta pe alt port, schimbam doar aici.
const api = axios.create({
  baseURL: 'http://localhost:8083/api'
})

// Adresa pentru notificarile live (WebSocket)
export const NOTIFICATIONS_SOCKET_URL = 'ws://localhost:8083/ws/notifications'

// Extrage mesajul de eroare trimis de server (ex. "Department still has staff"),
// ca sa-l putem arata utilizatorului
export function errorMessage(error) {
  if (error.response && error.response.data && error.response.data.message) {
    return error.response.data.message
  }
  return 'Serverul nu răspunde. Verifică dacă aplicația Spring Boot este pornită.'
}

// Text pe intelesul utilizatorului pentru valorile din baza de date
export const ROLES = [
  { title: 'Medic', value: 'DOCTOR' },
  { title: 'Asistent(ă)', value: 'NURSE' }
]

export function roleLabel(role) {
  return role === 'DOCTOR' ? 'Medic' : 'Asistent(ă)'
}

export const MONTHS = [
  'Ianuarie', 'Februarie', 'Martie', 'Aprilie', 'Mai', 'Iunie',
  'Iulie', 'August', 'Septembrie', 'Octombrie', 'Noiembrie', 'Decembrie'
]

export const WEEK_DAYS = {
  MONDAY: 'luni', TUESDAY: 'marți', WEDNESDAY: 'miercuri', THURSDAY: 'joi',
  FRIDAY: 'vineri', SATURDAY: 'sâmbătă', SUNDAY: 'duminică'
}

// Statusul cererilor (concedii si disponibilitate folosesc aceleasi valori)
export const STATUSES = [
  { title: 'În așteptare', value: 'PENDING' },
  { title: 'Aprobat', value: 'APPROVED' },
  { title: 'Respins', value: 'REJECTED' }
]

export function statusLabel(status) {
  const found = STATUSES.find(s => s.value === status)
  return found ? found.title : status
}

export function statusColor(status) {
  if (status === 'APPROVED') return 'success'
  if (status === 'REJECTED') return 'error'
  return 'warning'
}

// Ziua unei cereri de disponibilitate: "în fiecare luni" sau o data anume
export function describeDay(constraint) {
  if (constraint.dayOfWeek) {
    return 'în fiecare ' + WEEK_DAYS[constraint.dayOfWeek]
  }
  return constraint.specificDate
}

export default api
