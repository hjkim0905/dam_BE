package app.dam.push;

import app.dam.entry.EntryKept;
import app.dam.entry.EntryRepository;
import app.dam.room.RoomService;
import app.dam.user.User;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 매일 알림과 짝 알림을 실제로 보낸다. 같은 날 같은 종류는 한 번만 간다.
 * 그 약속은 notification_logs 의 유니크 키가 지킨다. 기록을 먼저 남기고 보낸다.
 */
@Component
public class PushNotifier {

    private static final Logger log = LoggerFactory.getLogger(PushNotifier.class);
    private static final String DAILY = "DAILY";
    private static final String PARTNER = "PARTNER";

    private final NotificationSettingRepository settings;
    private final NotificationLogRepository logs;
    private final PushTokenRepository tokens;
    private final EntryRepository entries;
    private final RoomService rooms;
    private final ExpoPush expo;
    private final PushProperties properties;

    PushNotifier(NotificationSettingRepository settings, NotificationLogRepository logs,
                 PushTokenRepository tokens, EntryRepository entries, RoomService rooms,
                 ExpoPush expo, PushProperties properties) {
        this.settings = settings;
        this.logs = logs;
        this.tokens = tokens;
        this.entries = entries;
        this.rooms = rooms;
        this.expo = expo;
        this.properties = properties;
    }

    /**
     * 1분마다 매일 알림을 켠 사람을 훑는다.
     * ponytail: 켠 사람 전부를 매번 읽는다. 수천 명이 되면 다음 알림 시각을 UTC 로 저장해 그 시각만 고른다.
     */
    @Scheduled(cron = "0 * * * * *")
    public void remindDaily() {
        if (!properties.dailyEnabled()) return;
        for (NotificationSetting setting : settings.findByDailyEnabledTrue()) {
            try {
                remind(setting);
            } catch (RuntimeException e) {
                log.warn("매일 알림을 보내지 못했다 user={}", setting.getUserId(), e);
            }
        }
    }

    private void remind(NotificationSetting setting) {
        ZonedDateTime now = ZonedDateTime.now(setting.zone());
        if (!Reminders.isDue(setting.getDailyTime(), now.toLocalTime())) return;

        LocalDate today = now.toLocalDate();
        Long userId = setting.getUserId();
        if (logs.existsByUserIdAndKindAndSentOn(userId, DAILY, today)) return;

        Optional<User> partner = partnerOf(userId);
        boolean partnerKept = partner.isPresent() && entries.existsByUserIdAndEntryDate(partner.get().getId(), today);
        Reminders.dailyKind(entries.existsByUserIdAndEntryDate(userId, today), partnerKept, properties.partnerEnabled())
                .ifPresent(kind -> deliver(userId, DAILY, today,
                        PushMessages.body(kind, setting.getLang(), partner.map(User::getName).orElse(null))));
    }

    /** 저장이 커밋된 뒤, 요청 스레드 밖에서 보낸다. 알림이 느려도 담기 응답은 기다리지 않는다. */
    @Async
    @TransactionalEventListener
    public void onEntryKept(EntryKept kept) {
        if (!properties.partnerEnabled()) return;
        // 지난 날을 채운 것은 "방금 오늘을 담았어요"가 아니다.
        if (!kept.date().equals(LocalDate.now(kept.zone()))) return;

        Optional<User> partner = partnerOf(kept.userId());
        if (partner.isEmpty()) return;
        Long partnerId = partner.get().getId();

        Optional<NotificationSetting> setting = settings.findById(partnerId);
        if (setting.isEmpty() || !setting.get().isPartnerEnabled()) return;

        LocalDate partnerToday = LocalDate.now(setting.get().zone());
        if (entries.existsByUserIdAndEntryDate(partnerId, partnerToday)) return;

        String author = partnerOf(partnerId).map(User::getName).orElse(null);
        deliver(partnerId, PARTNER, partnerToday,
                PushMessages.body(PushMessages.Kind.PARTNER, setting.get().getLang(), author));
    }

    private Optional<User> partnerOf(Long userId) {
        Long roomId = rooms.currentRoomId(userId);
        return roomId == null ? Optional.empty() : rooms.partnerOf(roomId, userId);
    }

    private void deliver(Long userId, String kind, LocalDate on, String body) {
        List<String> to = tokens.findByUserId(userId).stream().map(PushToken::getToken).toList();
        if (to.isEmpty()) return;
        try {
            logs.saveAndFlush(new NotificationLog(userId, kind, on));
        } catch (DataIntegrityViolationException alreadySent) {
            return;
        }
        List<String> dead = expo.send(to, PushMessages.TITLE, body, kind);
        if (!dead.isEmpty()) tokens.deleteByTokenIn(dead);
    }
}
