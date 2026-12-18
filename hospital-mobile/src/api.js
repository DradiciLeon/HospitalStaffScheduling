// [Mobil] [Comun] adresa serverului (IP-ul laptopului, luat automat de la Expo) si functia request()
import Constants from 'expo-constants'

// Telefonul nu poate folosi "localhost" (acela ar fi chiar telefonul).
// Expo Go stie deja IP-ul laptopului (de acolo a descarcat aplicatia), asa ca il refolosim pentru serverul Spring.
const hostUri = Constants.expoConfig && Constants.expoConfig.hostUri
const host = hostUri ? hostUri.split(':')[0] : 'localhost'

export const SERVER_URL = 'http://' + host + ':8083'
export const SOCKET_URL = 'ws://' + host + ':8083/ws/notifications'

// O singura functie care vorbeste cu serverul; toate ecranele trec prin ea.
// timeoutMs: cat asteptam raspunsul (AI-ul are nevoie de mai mult timp)
async function request(method, path, body, timeoutMs = 10000) {
  const controller = new AbortController()
  const timer = setTimeout(() => controller.abort(), timeoutMs)
  let response
  try {
    response = await fetch(SERVER_URL + '/api' + path, {
      method,
      headers: body ? { 'Content-Type': 'application/json' } : undefined,
      body: body ? JSON.stringify(body) : undefined,
      signal: controller.signal
    })
  } catch (e) {
    throw new Error('Nu mă pot conecta la server (' + SERVER_URL + '). ' +
      'Verifică dacă Spring Boot e pornit și dacă telefonul e pe același Wi-Fi cu laptopul.')
  } finally {
    clearTimeout(timer)
  }

  if (!response.ok) {
    // Serverul trimite motivul in campul "message" (ex. "Leave overlaps another request")
    let message = 'Serverul a răspuns cu eroarea ' + response.status
    try {
      const data = await response.json()
      if (data.message) {
        message = data.message
      }
    } catch (e) {
      // raspuns fara JSON: pastram mesajul general
    }
    throw new Error(message)
  }
  // 204 = sters cu succes, fara continut
  return response.status === 204 ? null : response.json()
}

const api = {
  get: (path) => request('GET', path),
  post: (path, body, timeoutMs) => request('POST', path, body, timeoutMs),
  delete: (path) => request('DELETE', path)
}

export default api
