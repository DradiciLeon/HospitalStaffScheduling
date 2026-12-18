// [Mobil] [Notificări] tabul Notificari: lista si starea conexiunii live
import { StyleSheet, Text, View } from 'react-native'
import { formatDateTime } from '../format'
import { Button, Card, Screen, colors, styles as ui } from '../ui'

// Lista notificarilor. Conexiunea live (WebSocket) e tinuta in App.js,
// ca notificarile sa soseasca indiferent pe ce ecran esti.
export default function NotificationsScreen({ notifications, live, onReconnect }) {
  return (
    <Screen title="Notificări" subtitle="Aprobări, programe publicate și ture schimbate, pe loc.">
      <View style={styles.status}>
        <View style={[styles.dot, { backgroundColor: live ? colors.success : colors.muted }]} />
        <Text style={ui.muted}>{live ? 'Conectat live la server' : 'Deconectat de la server'}</Text>
      </View>
      {!live ? <Button title="Reconectează" kind="secondary" onPress={onReconnect} /> : null}

      <View style={{ height: 12 }} />
      {notifications.length === 0 ? <Text style={ui.muted}>Nicio notificare.</Text> : null}
      {notifications.map(notification => (
        <Card key={notification.id}>
          <Text style={ui.muted}>{formatDateTime(notification.createdAt)}</Text>
          <Text style={[ui.text, { marginTop: 4, lineHeight: 21 }]}>{notification.message}</Text>
        </Card>
      ))}
    </Screen>
  )
}

const styles = StyleSheet.create({
  status: { flexDirection: 'row', alignItems: 'center' },
  dot: { width: 10, height: 10, borderRadius: 5, marginRight: 8 }
})
