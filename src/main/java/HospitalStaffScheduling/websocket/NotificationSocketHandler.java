// [Notificări] conexiunile live: tine minte cine e conectat si trimite notificarile
package HospitalStaffScheduling.websocket;

import HospitalStaffScheduling.model.Notification;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// Tine minte cine e conectat si ii trimite notificarile pe loc.
// Aplicatia (frontend/mobil) se conecteaza la: ws://localhost:8083/ws/notifications?staffId=6
@Component
public class NotificationSocketHandler extends TextWebSocketHandler {

    // Cheia = id-ul angajatului; valoarea = conexiunile lui deschise (ex. laptop + telefon).
    // "Concurrent" pentru ca mai multi utilizatori se pot conecta/deconecta in acelasi timp.
    private final Map<Long, Set<WebSocketSession>> sessionsByStaff = new ConcurrentHashMap<>();
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long staffId = readStaffId(session);
        if (staffId == null) {
            // Fara staffId nu stim cui sa trimitem mesajele, deci inchidem conexiunea
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        sessionsByStaff.computeIfAbsent(staffId, id -> ConcurrentHashMap.newKeySet()).add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        for (Set<WebSocketSession> sessions : sessionsByStaff.values()) {
            sessions.remove(session);
        }
    }

    // Trimite notificarea tuturor conexiunilor deschise ale angajatului.
    // Daca nu e conectat, nu facem nimic: notificarea e oricum salvata in baza.
    public void send(Notification notification) {
        Set<WebSocketSession> sessions = sessionsByStaff.get(notification.getStaff().getId());
        if (sessions == null) {
            return;
        }
        String json = jsonMapper.writeValueAsString(Map.of(
                "id", notification.getId(),
                "message", notification.getMessage(),
                "createdAt", notification.getCreatedAt().toString()));

        for (WebSocketSession session : sessions) {
            if (!session.isOpen()) {
                continue;
            }
            try {
                // O conexiune WebSocket nu accepta doua trimiteri simultane, de aici "synchronized"
                synchronized (session) {
                    session.sendMessage(new TextMessage(json));
                }
            } catch (IOException e) {
                // Conexiunea s-a rupt intre timp; angajatul va vedea notificarea din baza
            }
        }
    }

    // Citeste "staffId" din adresa conexiunii (?staffId=6)
    private Long readStaffId(WebSocketSession session) {
        if (session.getUri() == null) {
            return null;
        }
        String value = UriComponentsBuilder.fromUri(session.getUri()).build()
                .getQueryParams().getFirst("staffId");
        try {
            return value == null ? null : Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
