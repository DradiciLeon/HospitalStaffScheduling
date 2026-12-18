// [Mobil] [Meniu] [Notificări] scheletul aplicatiei mobile: meniul de jos, Iesire, notificarile live (WebSocket), bannerul
import { useEffect, useState } from 'react'
import { Pressable, StyleSheet, Text, View } from 'react-native'
import { StatusBar } from 'expo-status-bar'
import Constants from 'expo-constants'
import api, { SOCKET_URL } from './src/api'
import { colors } from './src/ui'
import LoginScreen from './src/screens/LoginScreen'
import MyShiftsScreen from './src/screens/MyShiftsScreen'
import TeamScreen from './src/screens/TeamScreen'
import RequestsScreen from './src/screens/RequestsScreen'
import NotificationsScreen from './src/screens/NotificationsScreen'

// Meniul de jos al aplicatiei
const TABS = [
  { key: 'shifts', title: 'Ture' },
  { key: 'team', title: 'Secția' },
  { key: 'requests', title: 'Cereri' },
  { key: 'notifications', title: 'Notificări' }
]

export default function App() {
  const [user, setUser] = useState(null)
  const [tab, setTab] = useState('shifts')
  const [notifications, setNotifications] = useState([])
  const [unread, setUnread] = useState(0)
  const [live, setLive] = useState(false)
  const [banner, setBanner] = useState('')
  // Creste la fiecare notificare noua; ecranele il urmaresc si isi reincarca datele
  const [refreshKey, setRefreshKey] = useState(0)
  // Creste cand apesi "Reconecteaza", ca sa deschidem din nou conexiunea live
  const [connectionAttempt, setConnectionAttempt] = useState(0)

  // Dupa intrare: notificarile vechi din baza + conexiunea live (WebSocket)
  useEffect(() => {
    if (!user) {
      return
    }
    api.get('/notifications')
      .then(all => setNotifications(all.filter(n => n.staff.id === user.id).reverse()))   // cele mai noi primele
      .catch(() => {})

    const socket = new WebSocket(SOCKET_URL + '?staffId=' + user.id)
    socket.onopen = () => setLive(true)
    socket.onclose = () => setLive(false)
    socket.onerror = () => setLive(false)
    socket.onmessage = (event) => {
      const notification = JSON.parse(event.data)
      setNotifications(list => [notification, ...list])
      setUnread(count => count + 1)
      setBanner(notification.message)
      setRefreshKey(key => key + 1)
    }
    // La iesire (sau reconectare) inchidem conexiunea veche
    return () => socket.close()
  }, [user, connectionAttempt])

  // Bannerul de sus dispare singur dupa 5 secunde
  useEffect(() => {
    if (!banner) {
      return
    }
    const timer = setTimeout(() => setBanner(''), 5000)
    return () => clearTimeout(timer)
  }, [banner])

  function openTab(key) {
    setTab(key)
    if (key === 'notifications') {
      setUnread(0)
    }
  }

  function logout() {
    setUser(null)
    setTab('shifts')
    setNotifications([])
    setUnread(0)
  }

  if (!user) {
    return (
      <View style={[styles.app, { paddingTop: Constants.statusBarHeight }]}>
        <StatusBar style="dark" />
        <LoginScreen onLogin={setUser} />
      </View>
    )
  }

  return (
    <View style={styles.app}>
      <StatusBar style="light" />

      {/* Bara de sus: cine e logat si iesirea */}
      <View style={styles.topBar}>
        <View style={{ flex: 1 }}>
          <Text style={styles.topName}>{user.name}</Text>
          <Text style={styles.topDepartment}>{user.department.name}</Text>
        </View>
        <Pressable onPress={logout} hitSlop={10} style={styles.logout}>
          <Text style={styles.logoutText}>Ieșire</Text>
        </Pressable>
      </View>

      {/* Notificare noua: apare sus cateva secunde; apasand-o deschizi lista */}
      {banner ? (
        <Pressable style={styles.banner} onPress={() => { setBanner(''); openTab('notifications') }}>
          <Text style={styles.bannerText}>🔔 {banner}</Text>
        </Pressable>
      ) : null}

      <View style={{ flex: 1 }}>
        {tab === 'shifts' ? <MyShiftsScreen user={user} refreshKey={refreshKey} /> : null}
        {tab === 'team' ? <TeamScreen user={user} refreshKey={refreshKey} /> : null}
        {tab === 'requests' ? <RequestsScreen user={user} refreshKey={refreshKey} /> : null}
        {tab === 'notifications'
          ? <NotificationsScreen notifications={notifications} live={live}
                                 onReconnect={() => setConnectionAttempt(n => n + 1)} />
          : null}
      </View>

      {/* Meniul de jos */}
      <View style={styles.tabBar}>
        {TABS.map(item => {
          const active = tab === item.key
          return (
            <Pressable key={item.key} onPress={() => openTab(item.key)} style={styles.tabItem}>
              <View style={[styles.tabMarker, active && styles.tabMarkerActive]} />
              <View style={styles.tabLabel}>
                <Text style={[styles.tabText, active && styles.tabTextActive]}>{item.title}</Text>
                {/* Numarul notificarilor necitite, langa eticheta */}
                {item.key === 'notifications' && unread > 0 ? (
                  <View style={styles.unread}><Text style={styles.unreadText}>{unread}</Text></View>
                ) : null}
              </View>
            </Pressable>
          )
        })}
      </View>
    </View>
  )
}

const styles = StyleSheet.create({
  app: { flex: 1, backgroundColor: colors.background },
  topBar: {
    flexDirection: 'row', alignItems: 'center', backgroundColor: colors.ink,
    // Lasam loc sus pentru bara telefonului (ora, baterie)
    paddingHorizontal: 18, paddingBottom: 12, paddingTop: Constants.statusBarHeight + 12
  },
  topName: { color: '#fff', fontSize: 17, fontWeight: '700' },
  topDepartment: { color: '#B9C7CB', fontSize: 13 },
  logout: { borderWidth: 1, borderColor: '#B9C7CB', borderRadius: 8, paddingHorizontal: 12, paddingVertical: 6 },
  logoutText: { color: '#fff', fontWeight: '600' },
  banner: { backgroundColor: colors.day, paddingHorizontal: 18, paddingVertical: 12 },
  bannerText: { color: colors.ink, fontSize: 15, fontWeight: '600' },
  // Jos lasam loc pentru bara de navigare a telefonului
  tabBar: {
    flexDirection: 'row', backgroundColor: colors.surface, borderTopWidth: 1, borderTopColor: colors.line,
    paddingBottom: 22
  },
  tabItem: { flex: 1, alignItems: 'center', paddingTop: 0, paddingBottom: 8 },
  tabMarker: { height: 3, width: '60%', borderRadius: 2, backgroundColor: 'transparent', marginBottom: 9 },
  tabMarkerActive: { backgroundColor: colors.primary },
  tabLabel: { flexDirection: 'row', alignItems: 'center' },
  tabText: { fontSize: 13, color: colors.muted, fontWeight: '600' },
  tabTextActive: { color: colors.primary },
  unread: {
    marginLeft: 4, backgroundColor: colors.error, borderRadius: 9,
    minWidth: 18, height: 18, alignItems: 'center', justifyContent: 'center', paddingHorizontal: 4
  },
  unreadText: { color: '#fff', fontSize: 11, fontWeight: '700' }
})
