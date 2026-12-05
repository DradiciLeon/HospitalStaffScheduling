package HospitalStaffScheduling.service;

import HospitalStaffScheduling.model.Notification;
import HospitalStaffScheduling.model.Staff;
import HospitalStaffScheduling.repository.NotificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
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
        return notificationRepository.save(notification);
    }
}
