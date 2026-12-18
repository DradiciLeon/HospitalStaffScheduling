// [Mobil] [Turele mele] tabul Ture: turele mele pe luna, cu ore si nopti
import { useEffect, useState } from 'react'
import { StyleSheet, Text, View } from 'react-native'
import api from '../api'
import { WEEK_DAY_NAMES, interval, isNight, parseDate, pad, shiftHours, todayText } from '../format'
import { Card, ErrorBox, MonthSwitcher, Screen, colors, styles as ui } from '../ui'

// Turele angajatului, filtrate pe luna aleasa (doar din programele publicate)
export default function MyShiftsScreen({ user, refreshKey }) {
  const now = new Date()
  const [year, setYear] = useState(now.getFullYear())
  const [month, setMonth] = useState(now.getMonth() + 1)
  const [shifts, setShifts] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [firstLoad, setFirstLoad] = useState(true)

  async function load() {
    setLoading(true)
    setError('')
    try {
      const all = await api.get('/staff/' + user.id + '/shifts')
      all.sort((a, b) => a.workDate.localeCompare(b.workDate))
      setShifts(all)
      // Prima data sarim direct la luna urmatoarei ture (de obicei programul e facut pentru luna viitoare)
      if (firstLoad) {
        const next = all.find(shift => shift.workDate >= todayText())
        if (next) {
          setYear(Number(next.workDate.substring(0, 4)))
          setMonth(Number(next.workDate.substring(5, 7)))
        }
        setFirstLoad(false)
      }
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  // Reincarcam si cand vine o notificare noua (ex. managerul a publicat programul)
  useEffect(() => {
    load()
  }, [refreshKey])

  const prefix = year + '-' + pad(month)
  const monthShifts = shifts.filter(shift => shift.workDate.startsWith(prefix))
  const totalHours = monthShifts.reduce((sum, shift) => sum + shiftHours(shift.shiftType), 0)
  const nights = monthShifts.filter(shift => isNight(shift.shiftType)).length
  const today = todayText()

  return (
    <Screen title="Turele mele" subtitle="Din programele publicate de manager." onRefresh={load} refreshing={loading}>
      <ErrorBox message={error} />
      <MonthSwitcher year={year} month={month} onChange={(y, m) => { setYear(y); setMonth(m) }} />

      {/* Rezumatul lunii */}
      <View style={styles.summary}>
        <Summary value={monthShifts.length} label="ture" />
        <Summary value={totalHours} label="ore" />
        <Summary value={nights} label="nopți" />
      </View>

      {monthShifts.length === 0
        ? <Text style={ui.muted}>Nu ai ture publicate în luna aceasta.</Text>
        : monthShifts.map(shift => {
          const night = isNight(shift.shiftType)
          const date = parseDate(shift.workDate)
          const past = shift.workDate < today
          return (
            <Card key={shift.id} style={[styles.row, past && styles.past]}>
              <View style={styles.date}>
                <Text style={styles.dayNumber}>{date.getDate()}</Text>
                <Text style={ui.muted}>{WEEK_DAY_NAMES[date.getDay()]}</Text>
              </View>
              {/* Blocul colorat: galben = zi, indigo = noapte */}
              <View style={[styles.block, { backgroundColor: night ? colors.night : colors.day }]}>
                <Text style={[styles.blockText, { color: night ? '#fff' : colors.ink }]}>{night ? 'N' : 'Z'}</Text>
              </View>
              <View style={{ flex: 1 }}>
                <Text style={ui.text}>Tura de {night ? 'noapte' : 'zi'}</Text>
                <Text style={ui.muted}>{interval(shift.shiftType)}{shift.workDate === today ? ' · azi' : ''}</Text>
              </View>
            </Card>
          )
        })}
    </Screen>
  )
}

function Summary({ value, label }) {
  return (
    <View style={styles.summaryItem}>
      <Text style={styles.summaryValue}>{value}</Text>
      <Text style={ui.muted}>{label}</Text>
    </View>
  )
}

const styles = StyleSheet.create({
  summary: { flexDirection: 'row', gap: 10, marginBottom: 14 },
  summaryItem: {
    flex: 1, backgroundColor: colors.surface, borderRadius: 12, borderWidth: 1, borderColor: colors.line,
    paddingVertical: 12, alignItems: 'center'
  },
  summaryValue: { fontSize: 24, fontWeight: '700', color: colors.ink },
  row: { flexDirection: 'row', alignItems: 'center', paddingVertical: 12 },
  past: { opacity: 0.55 },
  date: { width: 72 },
  dayNumber: { fontSize: 22, fontWeight: '700', color: colors.ink },
  block: { width: 36, height: 36, borderRadius: 7, alignItems: 'center', justifyContent: 'center', marginRight: 12 },
  blockText: { fontWeight: '700', fontSize: 15 }
})
