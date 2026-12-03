package app.dam.push;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

    boolean existsByUserIdAndKindAndSentOn(Long userId, String kind, LocalDate sentOn);
}
