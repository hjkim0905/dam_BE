package app.dam.push;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * 알림을 받는 시각은 그 사람이 선 자리의 시각이다. 서버 시각으로 두면 일본이나
 * 해외에 있는 사람에게 엉뚱한 때 간다.
 */
@Entity
@Table(name = "notification_settings")
public class NotificationSetting {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "daily_enabled", nullable = false)
    private boolean dailyEnabled;

    @Column(name = "daily_time", nullable = false)
    private LocalTime dailyTime;

    @Column(name = "partner_enabled", nullable = false)
    private boolean partnerEnabled;

    @Column(nullable = false, length = 64)
    private String zone;

    @Column(nullable = false, length = 8)
    private String lang;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected NotificationSetting() {
    }

    NotificationSetting(Long userId, LocalTime dailyTime, ZoneId zone, String lang) {
        this.userId = userId;
        this.dailyEnabled = true;
        this.dailyTime = dailyTime;
        this.partnerEnabled = true;
        this.zone = zone.getId();
        this.lang = lang;
        this.updatedAt = LocalDateTime.now();
    }

    /** 앱을 열 때마다 부른다. 여행 중이면 그곳 시각으로 따라간다. */
    void locate(ZoneId zone, String lang) {
        this.zone = zone.getId();
        this.lang = lang;
        this.updatedAt = LocalDateTime.now();
    }

    void change(Boolean dailyEnabled, LocalTime dailyTime, Boolean partnerEnabled) {
        if (dailyEnabled != null) this.dailyEnabled = dailyEnabled;
        if (dailyTime != null) this.dailyTime = dailyTime;
        if (partnerEnabled != null) this.partnerEnabled = partnerEnabled;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getUserId() {
        return userId;
    }

    public boolean isDailyEnabled() {
        return dailyEnabled;
    }

    public LocalTime getDailyTime() {
        return dailyTime;
    }

    public boolean isPartnerEnabled() {
        return partnerEnabled;
    }

    public ZoneId zone() {
        return ZoneId.of(zone);
    }

    public String getLang() {
        return lang;
    }
}
