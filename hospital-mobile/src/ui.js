import { ActivityIndicator, Pressable, RefreshControl, ScrollView, StyleSheet, Text, View } from 'react-native'
import { MONTHS } from './format'

// Aceleasi culori ca in aplicatia web "Garda"
export const colors = {
  background: '#F2F5F4',
  surface: '#FFFFFF',
  ink: '#17303A',
  muted: '#5B6E74',
  line: '#D5DEDB',
  primary: '#0F6B66',
  primarySoft: '#E4F1EF',
  day: '#EFAF3C',
  night: '#2B3770',
  error: '#B3261E',
  warning: '#A8650F',
  success: '#2E7D4F'
}

// Pagina unui ecran: titlu, subtitlu si continut care se poate trage in jos pentru reincarcare
export function Screen({ title, subtitle, onRefresh, refreshing = false, children }) {
  return (
    <ScrollView
      style={styles.screen}
      contentContainerStyle={styles.screenContent}
      keyboardShouldPersistTaps="handled"
      refreshControl={onRefresh ? <RefreshControl refreshing={refreshing} onRefresh={onRefresh} /> : undefined}
    >
      {title ? <Text style={styles.title}>{title}</Text> : null}
      {subtitle ? <Text style={styles.subtitle}>{subtitle}</Text> : null}
      {children}
    </ScrollView>
  )
}

export function Card({ children, style }) {
  return <View style={[styles.card, style]}>{children}</View>
}

// Buton principal (verde) sau secundar (verde deschis)
export function Button({ title, onPress, kind = 'primary', loading = false, disabled = false }) {
  const secondary = kind === 'secondary'
  return (
    <Pressable
      onPress={onPress}
      disabled={disabled || loading}
      style={({ pressed }) => [
        styles.button,
        secondary && styles.buttonSecondary,
        (disabled || loading) && styles.buttonDisabled,
        pressed && styles.pressed
      ]}
    >
      {loading
        ? <ActivityIndicator color={secondary ? colors.primary : '#fff'} />
        : <Text style={[styles.buttonText, secondary && styles.buttonTextSecondary]}>{title}</Text>}
    </Pressable>
  )
}

// Un rand de optiuni din care alegi una (ex. zilele saptamanii, tura)
export function Choices({ options, value, onChange }) {
  return (
    <View style={styles.choices}>
      {options.map(option => {
        const selected = option.value === value
        return (
          <Pressable key={String(option.value)} onPress={() => onChange(option.value)}
                     style={[styles.choice, selected && styles.choiceSelected]}>
            <Text style={[styles.choiceText, selected && styles.choiceTextSelected]}>{option.label}</Text>
          </Pressable>
        )
      })}
    </View>
  )
}

export function StatusBadge({ status }) {
  const color = status === 'APPROVED' ? colors.success : status === 'REJECTED' ? colors.error : colors.warning
  const label = status === 'APPROVED' ? 'Aprobat' : status === 'REJECTED' ? 'Respins' : 'În așteptare'
  return (
    <View style={[styles.badge, { borderColor: color }]}>
      <Text style={[styles.badgeText, { color }]}>{label}</Text>
    </View>
  )
}

export function ErrorBox({ message }) {
  if (!message) {
    return null
  }
  return (
    <View style={styles.errorBox}>
      <Text style={styles.errorText}>{message}</Text>
    </View>
  )
}

// "‹ Ianuarie 2027 ›": schimba luna afisata
export function MonthSwitcher({ year, month, onChange }) {
  const move = (step) => {
    let newMonth = month + step
    let newYear = year
    if (newMonth < 1) { newMonth = 12; newYear-- }
    if (newMonth > 12) { newMonth = 1; newYear++ }
    onChange(newYear, newMonth)
  }
  return (
    <View style={styles.monthSwitcher}>
      <Pressable onPress={() => move(-1)} style={styles.arrow} accessibilityLabel="Luna anterioară">
        <Text style={styles.arrowText}>‹</Text>
      </Pressable>
      <Text style={styles.monthText}>{MONTHS[month - 1]} {year}</Text>
      <Pressable onPress={() => move(1)} style={styles.arrow} accessibilityLabel="Luna următoare">
        <Text style={styles.arrowText}>›</Text>
      </Pressable>
    </View>
  )
}

export const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.background },
  screenContent: { padding: 18, paddingBottom: 40 },
  title: { fontSize: 28, fontWeight: '700', color: colors.ink },
  subtitle: { fontSize: 15, color: colors.muted, marginTop: 4, marginBottom: 16, lineHeight: 21 },
  sectionTitle: { fontSize: 17, fontWeight: '700', color: colors.ink, marginTop: 8, marginBottom: 10 },
  label: { fontSize: 14, fontWeight: '600', color: colors.ink, marginBottom: 6, marginTop: 10 },
  text: { fontSize: 15, color: colors.ink },
  muted: { fontSize: 14, color: colors.muted },
  card: {
    backgroundColor: colors.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: colors.line,
    padding: 16,
    marginBottom: 12
  },
  input: {
    borderWidth: 1,
    borderColor: colors.line,
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 10,
    fontSize: 16,
    color: colors.ink,
    backgroundColor: '#fff'
  },
  button: {
    backgroundColor: colors.primary,
    borderRadius: 10,
    paddingVertical: 13,
    alignItems: 'center',
    marginTop: 14
  },
  buttonSecondary: { backgroundColor: colors.primarySoft },
  buttonDisabled: { opacity: 0.5 },
  buttonText: { color: '#fff', fontSize: 16, fontWeight: '600' },
  buttonTextSecondary: { color: colors.primary },
  pressed: { opacity: 0.75 },
  choices: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  choice: {
    borderWidth: 1,
    borderColor: colors.line,
    borderRadius: 20,
    paddingHorizontal: 14,
    paddingVertical: 8,
    backgroundColor: '#fff'
  },
  choiceSelected: { backgroundColor: colors.primary, borderColor: colors.primary },
  choiceText: { fontSize: 14, color: colors.ink },
  choiceTextSelected: { color: '#fff', fontWeight: '600' },
  badge: { borderWidth: 1, borderRadius: 12, paddingHorizontal: 8, paddingVertical: 2, alignSelf: 'flex-start' },
  badgeText: { fontSize: 12, fontWeight: '600' },
  errorBox: { backgroundColor: '#FBEAE9', borderRadius: 10, padding: 12, marginBottom: 12 },
  errorText: { color: colors.error, fontSize: 14, lineHeight: 20 },
  monthSwitcher: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    backgroundColor: colors.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: colors.line,
    marginBottom: 12
  },
  arrow: { paddingHorizontal: 20, paddingVertical: 8 },
  arrowText: { fontSize: 28, color: colors.primary, lineHeight: 32 },
  monthText: { fontSize: 17, fontWeight: '600', color: colors.ink }
})
