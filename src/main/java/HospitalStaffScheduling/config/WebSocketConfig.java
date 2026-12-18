// [Notificări] deschide adresa /ws/notifications
package HospitalStaffScheduling.config;

import HospitalStaffScheduling.websocket.NotificationSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

// Deschide adresa ws://localhost:8083/ws/notifications pentru notificarile live
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final NotificationSocketHandler notificationSocketHandler;

    public WebSocketConfig(NotificationSocketHandler notificationSocketHandler) {
        this.notificationSocketHandler = notificationSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // "*" = accepta conexiuni de oriunde (frontend Vue pe alt port, aplicatia mobila).
        // E potrivit pentru dezvoltare; intr-un spital real am restrange la adresele aplicatiilor noastre.
        registry.addHandler(notificationSocketHandler, "/ws/notifications")
                .setAllowedOrigins("*");
    }
}
