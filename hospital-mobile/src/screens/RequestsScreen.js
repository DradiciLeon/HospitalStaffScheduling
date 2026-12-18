// [Mobil] [Cererile mele] [Disponibilitate] [Concedii] [AI] tabul Cereri: disponibilitate (cu AI) si concediu
import { useEffect, useState } from 'react'
import { Alert, Platform, Pressable, StyleSheet, Text, TextInput, View } from 'react-native'
import api from '../api'
import { WEEK_DAYS, describeDay, isValidDate } from '../format'
import { Button, Card, Choices, ErrorBox, Screen, StatusBadge, colors, styles as ui } from '../ui'

const EMPTY_AVAILABILITY = { description: '', dayType: 'WEEKLY', dayOfWeek: 'MONDAY', specificDate: '', shiftTypeId: 0 }
const EMPTY_LEAVE = { startDate: '', endDate: '', reason: '' }

// Cererile angajatului catre manager: cand nu poate lucra (disponibilitate) si concedii
export default function RequestsScreen({ user, refreshKey }) {
  const [section, setSection] = useState('availability')
  const [availability, setAvailability] = useState([])
  const [leaves, setLeaves] = useState([])
  const [shiftTypes, setShiftTypes] = useState([])
  const [form, setForm] = useState(EMPTY_AVAILABILITY)
  const [leaveForm, setLeaveForm] = useState(EMPTY_LEAVE)
  const [analyzing, setAnalyzing] = useState(false)
  const [sending, setSending] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [info, setInfo] = useState('')

  async function load() {
    setLoading(true)
    try {
      const allAvailability = await api.get('/staff-constraints')
      setAvailability(allAvailability.filter(r => r.staff.id === user.id).reverse())
      const allLeaves = await api.get('/leave-requests')
      setLeaves(allLeaves.filter(l => l.staff.id === user.id).reverse())
      setShiftTypes(await api.get('/shift-types'))
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  // Reincarcam si cand vine o notificare (ex. managerul a aprobat o cerere)
  useEffect(() => {
    load()
  }, [refreshKey])

  // Schimba un singur camp din formular
  const update = (field, value) => setForm(current => ({ ...current, [field]: value }))
  const updateLeave = (field, value) => setLeaveForm(current => ({ ...current, [field]: value }))

  // AI-ul citeste fraza si completeaza campurile; angajatul verifica si apoi trimite
  async function fillWithAi() {
    setError('')
    setInfo('')
    if (!form.description.trim()) {
      setError('Scrie întâi o frază, de exemplu „Nu pot lucra lunea noaptea”.')
      return
    }
    setAnalyzing(true)
    try {
      // AI-ul local poate dura, asa ca asteptam pana la 2 minute
      const proposal = await api.post('/ai/parse-constraint', { text: form.description, staffId: user.id }, 120000)
      setForm(current => ({
        ...current,
        dayType: proposal.dayOfWeek ? 'WEEKLY' : 'DATE',
        dayOfWeek: proposal.dayOfWeek || 'MONDAY',
        specificDate: proposal.specificDate || '',
        shiftTypeId: proposal.shiftType ? proposal.shiftType.id : 0
      }))
      setInfo('Am completat câmpurile. Verifică-le, apoi apasă „Trimite cererea”.')
    } catch (e) {
      setError(e.message)
    } finally {
      setAnalyzing(false)
    }
  }

  async function sendAvailability() {
    setError('')
    setInfo('')
    const weekly = form.dayType === 'WEEKLY'
    if (!weekly && !isValidDate(form.specificDate)) {
      setError('Scrie data în forma an-lună-zi, de exemplu 2027-01-15.')
      return
    }
    setSending(true)
    try {
      await api.post('/staff-constraints', {
        staff: { id: user.id },
        dayOfWeek: weekly ? form.dayOfWeek : null,
        specificDate: weekly ? null : form.specificDate,
        shiftType: form.shiftTypeId ? { id: form.shiftTypeId } : null,
        description: form.description
      })
      setForm(EMPTY_AVAILABILITY)
      setInfo('Cererea a fost trimisă. Primești o notificare când managerul răspunde.')
      await load()
    } catch (e) {
      setError(e.message)
    } finally {
      setSending(false)
    }
  }

  async function sendLeave() {
    setError('')
    setInfo('')
    if (!isValidDate(leaveForm.startDate) || !isValidDate(leaveForm.endDate)) {
      setError('Scrie datele în forma an-lună-zi, de exemplu 2027-01-15.')
      return
    }
    if (leaveForm.endDate < leaveForm.startDate) {
      setError('Data de sfârșit trebuie să fie după data de început.')
      return
    }
    setSending(true)
    try {
      await api.post('/leave-requests', {
        staff: { id: user.id },
        startDate: leaveForm.startDate,
        endDate: leaveForm.endDate,
        reason: leaveForm.reason
      })
      setLeaveForm(EMPTY_LEAVE)
      setInfo('Cererea de concediu a fost trimisă.')
      await load()
    } catch (e) {
      setError(e.message)
    } finally {
      setSending(false)
    }
  }

  // Angajatul isi poate anula cererea cat timp managerul nu a raspuns
  function cancelAvailability(request) {
    const remove = async () => {
      try {
        await api.delete('/staff-constraints/' + request.id)
        await load()
      } catch (e) {
        setError(e.message)
      }
    }
    // Pe telefon cerem confirmare; in browser (folosit doar la test) stergem direct
    if (Platform.OS === 'web') {
      remove()
      return
    }
    Alert.alert('Anulezi cererea?', describeDay(request), [
      { text: 'Nu', style: 'cancel' },
      { text: 'Da, anulează', style: 'destructive', onPress: remove }
    ])
  }

  const shiftOptions = [{ value: 0, label: 'Toată ziua' }, ...shiftTypes.map(t => ({ value: t.id, label: t.name }))]
  const shiftName = (request) => request.shiftType ? 'tura ' + request.shiftType.name : 'toată ziua'

  return (
    <Screen title="Cererile mele" subtitle="Spune când nu poți lucra sau cere concediu. Managerul aprobă sau respinge."
            onRefresh={load} refreshing={loading}>
      {/* Comutator intre cele doua tipuri de cereri */}
      <View style={styles.tabs}>
        <Tab title="Disponibilitate" active={section === 'availability'} onPress={() => setSection('availability')} />
        <Tab title="Concediu" active={section === 'leave'} onPress={() => setSection('leave')} />
      </View>

      <ErrorBox message={error} />
      {info ? <View style={styles.infoBox}><Text style={styles.infoText}>{info}</Text></View> : null}

      {section === 'availability' ? (
        <>
          <Card>
            <Text style={[ui.label, { marginTop: 0 }]}>Când nu poți lucra? Scrie liber</Text>
            <TextInput style={[ui.input, { minHeight: 64, textAlignVertical: 'top' }]} multiline
                       placeholder="Ex: Nu pot lucra lunea noaptea, am copil mic" placeholderTextColor={colors.muted}
                       value={form.description} onChangeText={value => update('description', value)} />
            <Button title="Completează automat (AI)" kind="secondary" loading={analyzing} onPress={fillWithAi} />

            <Text style={ui.label}>Cât de des</Text>
            <Choices value={form.dayType} onChange={value => update('dayType', value)}
                     options={[{ value: 'WEEKLY', label: 'În fiecare săptămână' }, { value: 'DATE', label: 'O dată anume' }]} />

            {form.dayType === 'WEEKLY' ? (
              <>
                <Text style={ui.label}>Ziua</Text>
                <Choices value={form.dayOfWeek} onChange={value => update('dayOfWeek', value)} options={WEEK_DAYS} />
              </>
            ) : (
              <>
                <Text style={ui.label}>Data</Text>
                <TextInput style={ui.input} placeholder="2027-01-15" placeholderTextColor={colors.muted}
                           keyboardType="numbers-and-punctuation" maxLength={10}
                           value={form.specificDate} onChangeText={value => update('specificDate', value)} />
              </>
            )}

            <Text style={ui.label}>Tura</Text>
            <Choices value={form.shiftTypeId} onChange={value => update('shiftTypeId', value)} options={shiftOptions} />

            <Button title="Trimite cererea" loading={sending} onPress={sendAvailability} />
          </Card>

          <Text style={ui.sectionTitle}>Cererile trimise</Text>
          {availability.length === 0 ? <Text style={ui.muted}>Nicio cerere încă.</Text> : null}
          {availability.map(request => (
            <Card key={request.id}>
              <View style={styles.requestTop}>
                <StatusBadge status={request.status} />
                {request.status === 'PENDING' ? (
                  <Pressable onPress={() => cancelAvailability(request)} hitSlop={10}>
                    <Text style={styles.cancel}>Anulează</Text>
                  </Pressable>
                ) : null}
              </View>
              <Text style={[ui.text, { marginTop: 8 }]}>Nu pot {describeDay(request)}, {shiftName(request)}</Text>
              {request.description ? <Text style={ui.muted}>„{request.description}”</Text> : null}
            </Card>
          ))}
        </>
      ) : (
        <>
          <Card>
            <Text style={[ui.label, { marginTop: 0 }]}>De la</Text>
            <TextInput style={ui.input} placeholder="2027-02-10" placeholderTextColor={colors.muted}
                       keyboardType="numbers-and-punctuation" maxLength={10}
                       value={leaveForm.startDate} onChangeText={value => updateLeave('startDate', value)} />
            <Text style={ui.label}>Până la</Text>
            <TextInput style={ui.input} placeholder="2027-02-14" placeholderTextColor={colors.muted}
                       keyboardType="numbers-and-punctuation" maxLength={10}
                       value={leaveForm.endDate} onChangeText={value => updateLeave('endDate', value)} />
            <Text style={ui.label}>Motiv</Text>
            <TextInput style={ui.input} placeholder="Ex: concediu de odihnă" placeholderTextColor={colors.muted}
                       value={leaveForm.reason} onChangeText={value => updateLeave('reason', value)} />
            <Button title="Trimite cererea" loading={sending} onPress={sendLeave} />
          </Card>

          <Text style={ui.sectionTitle}>Concediile mele</Text>
          {leaves.length === 0 ? <Text style={ui.muted}>Nicio cerere încă.</Text> : null}
          {leaves.map(leave => (
            <Card key={leave.id}>
              <StatusBadge status={leave.status} />
              <Text style={[ui.text, { marginTop: 8 }]}>{leave.startDate} – {leave.endDate}</Text>
              {leave.reason ? <Text style={ui.muted}>{leave.reason}</Text> : null}
            </Card>
          ))}
        </>
      )}
    </Screen>
  )
}

function Tab({ title, active, onPress }) {
  return (
    <Pressable onPress={onPress} style={[styles.tab, active && styles.tabActive]}>
      <Text style={[styles.tabText, active && styles.tabTextActive]}>{title}</Text>
    </Pressable>
  )
}

const styles = StyleSheet.create({
  tabs: {
    flexDirection: 'row', backgroundColor: '#E2E9E7', borderRadius: 10, padding: 4, marginBottom: 14
  },
  tab: { flex: 1, paddingVertical: 9, alignItems: 'center', borderRadius: 8 },
  tabActive: { backgroundColor: colors.surface },
  tabText: { fontSize: 15, color: colors.muted, fontWeight: '600' },
  tabTextActive: { color: colors.ink },
  infoBox: { backgroundColor: colors.primarySoft, borderRadius: 10, padding: 12, marginBottom: 12 },
  infoText: { color: colors.primary, fontSize: 14, lineHeight: 20 },
  requestTop: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  cancel: { color: colors.error, fontWeight: '600' }
})
