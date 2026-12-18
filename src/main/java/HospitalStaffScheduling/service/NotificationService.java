// [Notificări] logica: notify() salveaza notificarea si o trimite live
package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.Notification;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.repository.NotificationRepository;
import HospitalStaffScheduling.websocket.NotificationSocketHandler;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationSocketHandler notificationSocketHandler;

    public NotificationService(NotificationRepository notificationRepository,
                               NotificationSocketHandler notificationSocketHandler) {
        this.notificationRepository = notificationRepository;
        this.notificationSocketHandler = notificationSocketHandler;
    }

    public List<Notification> findAll() {
        return notificationRepository.findAll();
    }

    public Notification findById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
    }

    // Apelata de alte servicii (ex. la aprobarea unui concediu), nu direct din Postman
    public Notification notify(Staff staff, String message) {
        Notification notification = new Notification();
        notification.setStaff(staff);
        notification.setMessage(message);
        notification.setSeen(false);
        notification.setCreatedAt(LocalDateTime.now());
        Notification saved = notificationRepository.save(notification);

        // Pe langa salvare, o trimitem live daca angajatul are aplicatia deschisa
        notificationSocketHandler.send(saved);
        return saved;
    }
}
