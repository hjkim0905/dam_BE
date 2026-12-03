package app.dam.push;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface NotificationSettingRepository extends JpaRepository<NotificationSetting, Long> {

    List<NotificationSetting> findByDailyEnabledTrue();
}
