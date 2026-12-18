// [Mobil] [Programul secției] tabul Sectia: cine e de garda ziua si noaptea in ziua aleasa
import { useEffect, useState } from 'react'
import { Pressable, ScrollView, StyleSheet, Text, View } from 'react-native'
import api from '../api'
import { WEEK_DAY_NAMES, WEEK_DAY_SHORT, interval, isNight, pad, roleLabel, todayText } from '../format'
import { Card, ErrorBox, MonthSwitcher, Screen, colors, styles as ui } from '../ui'

// Programul publicat al sectiei: alegi o zi si vezi cine e de garda ziua si noaptea
export default function TeamScreen({ user, refreshKey }) {
  const now = new Date()
  const [year, setYear] = useState(now.getFullYear())
  const [month, setMonth] = useState(now.getMonth() + 1)
  const [day, setDay] = useState(now.getDate())
  const [schedule, setSchedule] = useState(null)
  const [assignments, setAssignments] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  // devine true dupa ce am ales luna de pornire
  const [ready, setReady] = useState(false)

  // Prima data pornim de la luna urmatoarei ture a angajatului
  useEffect(() => {
    async function start() {
      try {
        const myShifts = await api.get('/staff/' + user.id + '/shifts')
        const next = myShifts.map(s => s.workDate).sort().find(date => date >= todayText())
        if (next) {
          setYear(Number(next.substring(0, 4)))
          setMonth(Number(next.substring(5, 7)))
          setDay(Number(next.substring(8, 10)))
        }
      } catch (e) {
        // daca nu merge, ramanem pe luna curenta; load() va arata eroarea
      }
      setReady(true)
    }
    start()
  }, [])

  // Reincarcam cand se schimba luna sau vine o notificare noua
  useEffect(() => {
    if (ready) {
      load()
    }
  }, [ready, year, month, refreshKey])

  async function load() {
    setLoading(true)
    setError('')
    try {
      // Doar programul PUBLICAT al sectiei; ciornele managerului nu se vad
      const schedules = await api.get('/schedules')
      const found = schedules.find(s =>
        s.department.id === user.department.id && s.year === year && s.month === month && s.status === 'PUBLISHED')
      setSchedule(found || null)
      setAssignments(found ? await api.get('/schedules/' + found.id + '/assignments') : [])
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  const daysInMonth = new Date(year, month, 0).getDate()
  const selectedDay = Math.min(day, daysInMonth)
  const dateText = year + '-' + pad(month) + '-' + pad(selectedDay)
  const ofDay = assignments.filter(a => a.workDate === dateText)
  const dayTeam = ofDay.filter(a => !isNight(a.shiftType))
  const nightTeam = ofDay.filter(a => isNight(a.shiftType))
  // Zilele in care lucreaza angajatul logat, ca sa le marcam pe banda de zile
  const myDays = new Set(assignments.filter(a => a.staff.id === user.id).map(a => Number(a.workDate.substring(8, 10))))

  const days = []
  for (let number = 1; number <= daysInMonth; number++) {
    days.push({ number, weekDay: new Date(year, month - 1, number).getDay() })
  }

  return (
    <Screen title="Secția mea" subtitle={user.department.name + ' · programul publicat'} onRefresh={load}
            refreshing={loading}>
      <ErrorBox message={error} />
      <MonthSwitcher year={year} month={month} onChange={(y, m) => { setYear(y); setMonth(m); setDay(1) }} />

      {!schedule && !loading
        ? <Text style={ui.muted}>Programul pentru luna aceasta nu a fost încă publicat.</Text>
        : null}

      {schedule ? (
        <>
          {/* Banda de zile: punctul verde = zi in care lucrezi si tu */}
          <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginBottom: 14 }}>
            {days.map(d => {
              const selected = d.number === selectedDay
              const weekend = d.weekDay === 0 || d.weekDay === 6
              return (
                <Pressable key={d.number} onPress={() => setDay(d.number)}
                           style={[styles.dayChip, weekend && styles.weekend, selected && styles.daySelected]}>
                  <Text style={[styles.dayShort, selected && styles.white]}>{WEEK_DAY_SHORT[d.weekDay]}</Text>
                  <Text style={[styles.dayNumber, selected && styles.white]}>{d.number}</Text>
                  <View style={[styles.dot, myDays.has(d.number) && { backgroundColor: selected ? '#fff' : colors.primary }]} />
                </Pressable>
              )
            })}
          </ScrollView>

          <Text style={ui.sectionTitle}>
            {WEEK_DAY_NAMES[new Date(year, month - 1, selectedDay).getDay()]}, {selectedDay}
          </Text>
          <Team title="Zi" color={colors.day} people={dayTeam} userId={user.id} />
          <Team title="Noapte" color={colors.night} people={nightTeam} userId={user.id} />
        </>
      ) : null}
    </Screen>
  )
}

// O tura (zi sau noapte) si oamenii de pe ea
function Team({ title, color, people, userId }) {
  return (
    <Card>
      <View style={styles.teamHeader}>
        <View style={[styles.swatch, { backgroundColor: color }]} />
        <Text style={styles.teamTitle}>{title}</Text>
        {people.length > 0 ? <Text style={ui.muted}>{interval(people[0].shiftType)}</Text> : null}
      </View>
      {people.length === 0 ? <Text style={ui.muted}>Nimeni programat.</Text> : null}
      {people.map(a => (
        <View key={a.id} style={[styles.member, a.staff.id === userId && styles.me]}>
          <Text style={ui.text}>{a.staff.name}{a.staff.id === userId ? ' (tu)' : ''}</Text>
          <Text style={ui.muted}>{roleLabel(a.staff.role)}</Text>
        </View>
      ))}
    </Card>
  )
}

const styles = StyleSheet.create({
  dayChip: {
    width: 48, paddingVertical: 8, marginRight: 6, borderRadius: 10, alignItems: 'center',
    backgroundColor: colors.surface, borderWidth: 1, borderColor: colors.line
  },
  weekend: { backgroundColor: '#E6ECEA' },
  daySelected: { backgroundColor: colors.primary, borderColor: colors.primary },
  dayShort: { fontSize: 12, color: colors.muted },
  dayNumber: { fontSize: 17, fontWeight: '700', color: colors.ink },
  white: { color: '#fff' },
  dot: { width: 6, height: 6, borderRadius: 3, marginTop: 4, backgroundColor: 'transparent' },
  teamHeader: { flexDirection: 'row', alignItems: 'center', marginBottom: 8 },
  swatch: { width: 14, height: 14, borderRadius: 3, marginRight: 8 },
  teamTitle: { fontSize: 16, fontWeight: '700', color: colors.ink, marginRight: 8 },
  member: {
    flexDirection: 'row', justifyContent: 'space-between', paddingVertical: 8, paddingHorizontal: 8,
    borderRadius: 8
  },
  me: { backgroundColor: colors.primarySoft }
})
