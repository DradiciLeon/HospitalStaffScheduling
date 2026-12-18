// Texte si calcule mici folosite de mai multe ecrane

export const MONTHS = [
  'Ianuarie', 'Februarie', 'Martie', 'Aprilie', 'Mai', 'Iunie',
  'Iulie', 'August', 'Septembrie', 'Octombrie', 'Noiembrie', 'Decembrie'
]

// Ordinea din JavaScript: 0 = duminica
export const WEEK_DAY_NAMES = ['duminică', 'luni', 'marți', 'miercuri', 'joi', 'vineri', 'sâmbătă']
export const WEEK_DAY_SHORT = ['Du', 'Lu', 'Ma', 'Mi', 'Jo', 'Vi', 'Sâ']

// Valorile din baza de date pentru zilele saptamanii, in ordinea de luni
export const WEEK_DAYS = [
  { value: 'MONDAY', label: 'luni' },
  { value: 'TUESDAY', label: 'marți' },
  { value: 'WEDNESDAY', label: 'miercuri' },
  { value: 'THURSDAY', label: 'joi' },
  { value: 'FRIDAY', label: 'vineri' },
  { value: 'SATURDAY', label: 'sâmbătă' },
  { value: 'SUNDAY', label: 'duminică' }
]

// Data de azi ca text "2027-01-05", dupa ora telefonului (nu dupa UTC)
export function todayText() {
  const d = new Date()
  return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
}

export function pad(number) {
  return number < 10 ? '0' + number : String(number)
}

// "2027-01-05" -> obiect Date la ora locala (fara decalaj de fus orar)
export function parseDate(text) {
  const [year, month, day] = text.split('-').map(Number)
  return new Date(year, month - 1, day)
}

export function isValidDate(text) {
  return /^\d{4}-\d{2}-\d{2}$/.test(text) && !isNaN(parseDate(text).getTime())
}

// Tura de noapte se termina "mai devreme" decat incepe (19:00 -> 07:00)
export function isNight(shiftType) {
  return shiftType.endTime < shiftType.startTime
}

export function interval(shiftType) {
  return shiftType.startTime.substring(0, 5) + '–' + shiftType.endTime.substring(0, 5)
}

// Cate ore are o tura (peste miezul noptii adunam 24h)
export function shiftHours(shiftType) {
  const toMinutes = (time) => Number(time.substring(0, 2)) * 60 + Number(time.substring(3, 5))
  let minutes = toMinutes(shiftType.endTime) - toMinutes(shiftType.startTime)
  if (minutes <= 0) {
    minutes += 24 * 60
  }
  return minutes / 60
}

// Ziua unei cereri de disponibilitate: "în fiecare luni" sau o data anume
export function describeDay(constraint) {
  if (constraint.dayOfWeek) {
    const found = WEEK_DAYS.find(d => d.value === constraint.dayOfWeek)
    return 'în fiecare ' + (found ? found.label : constraint.dayOfWeek)
  }
  return constraint.specificDate
}

// "2026-12-05T06:48:03.123" -> "2026-12-05 06:48"
export function formatDateTime(value) {
  return value ? value.replace('T', ' ').substring(0, 16) : ''
}

export function roleLabel(role) {
  return role === 'DOCTOR' ? 'Medic' : 'Asistent(ă)'
}
