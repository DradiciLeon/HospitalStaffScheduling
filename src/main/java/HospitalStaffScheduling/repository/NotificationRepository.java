// [Notificări] acces la tabelul notification
package HospitalStaffScheduling.repository;

import HospitalStaffScheduling.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
