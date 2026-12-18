// [Mobil] [Intrare] ecranul de intrare pe telefon: cauta si alege numele
import { useEffect, useState } from 'react'
import { ActivityIndicator, Pressable, StyleSheet, Text, TextInput, View } from 'react-native'
import api from '../api'
import { roleLabel } from '../format'
import { Button, Card, ErrorBox, Screen, colors, styles as ui } from '../ui'

// Intrarea angajatului: isi alege numele din lista (ca in aplicatia web, fara parola)
export default function LoginScreen({ onLogin }) {
  const [staff, setStaff] = useState([])
  const [search, setSearch] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  async function load() {
    setLoading(true)
    setError('')
    try {
      // Doar angajatii activi pot intra
      const all = await api.get('/staff')
      setStaff(all.filter(person => person.active))
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const visible = staff.filter(person => person.name.toLowerCase().includes(search.trim().toLowerCase()))

  return (
    <Screen title="" onRefresh={load}>
      {/* Semnul aplicatiei: jumatate zi (galben), jumatate noapte (indigo) */}
      <View style={styles.brand}>
        <View style={styles.mark}>
          <View style={[styles.half, { backgroundColor: colors.day }]} />
          <View style={[styles.half, { backgroundColor: colors.night }]} />
        </View>
        <Text style={styles.wordmark}>Gardă</Text>
      </View>
      <Text style={styles.tagline}>Turele tale, programul secției și cererile către manager, în buzunar.</Text>

      <Text style={ui.sectionTitle}>Cine ești?</Text>
      <ErrorBox message={error} />
      {error ? <Button title="Încearcă din nou" kind="secondary" onPress={load} /> : null}

      {loading ? <ActivityIndicator color={colors.primary} style={{ marginTop: 20 }} /> : null}

      {!loading && !error ? (
        <>
          <TextInput style={[ui.input, { marginBottom: 12 }]} placeholder="Caută după nume" value={search}
                     onChangeText={setSearch} placeholderTextColor={colors.muted} />
          <Card style={{ padding: 0 }}>
            {visible.length === 0 ? <Text style={[ui.muted, { padding: 16 }]}>Niciun angajat găsit.</Text> : null}
            {visible.map((person, index) => (
              <Pressable key={person.id} onPress={() => onLogin(person)}
                         style={({ pressed }) => [styles.person, index > 0 && styles.separator, pressed && ui.pressed]}>
                <View style={styles.initials}>
                  <Text style={styles.initialsText}>{initials(person.name)}</Text>
                </View>
                <View style={{ flex: 1 }}>
                  <Text style={ui.text}>{person.name}</Text>
                  <Text style={ui.muted}>{roleLabel(person.role)} · {person.department.name}</Text>
                </View>
                <Text style={styles.chevron}>›</Text>
              </Pressable>
            ))}
          </Card>
        </>
      ) : null}
    </Screen>
  )
}

// "Maria Popa" -> "MP"
function initials(name) {
  return name.split(' ').map(part => part.charAt(0)).join('').substring(0, 2).toUpperCase()
}

const styles = StyleSheet.create({
  brand: { flexDirection: 'row', alignItems: 'center', marginTop: 12 },
  mark: { width: 40, height: 40, borderRadius: 20, overflow: 'hidden', flexDirection: 'row', marginRight: 12 },
  half: { flex: 1 },
  wordmark: { fontSize: 44, fontWeight: '800', color: colors.ink },
  tagline: { fontSize: 16, color: colors.muted, marginTop: 8, marginBottom: 20, lineHeight: 22 },
  person: { flexDirection: 'row', alignItems: 'center', padding: 14 },
  separator: { borderTopWidth: 1, borderTopColor: colors.line },
  initials: {
    width: 40, height: 40, borderRadius: 20, backgroundColor: colors.primarySoft,
    alignItems: 'center', justifyContent: 'center', marginRight: 12
  },
  initialsText: { color: colors.primary, fontWeight: '700' },
  chevron: { fontSize: 26, color: colors.muted }
})
