package app.dam.push;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Optional;

/** 매일 알림을 보낼지, 보낸다면 무슨 말로 보낼지. 저장소 없이 판단만 한다. */
final class Reminders {

    /**
     * 정각 한 번만 보면 서버가 그 1분에 멈춰 있었을 때 그날 알림이 사라진다. 그래서
     * 정한 시각부터 이만큼은 늦게라도 보낸다. 더 늦으면 엉뚱한 때 울리므로 건너뛴다.
     */
    static final Duration GRACE = Duration.ofHours(2);

    private Reminders() {
    }

    /** 자정을 넘기는 시각(예: 23:30 + 2시간)은 그날 자정까지만 본다. 다음 날은 새 하루다. */
    static boolean isDue(LocalTime at, LocalTime now) {
        if (now.isBefore(at)) return false;
        LocalTime until = at.plus(GRACE);
        boolean wrapped = until.isBefore(at);
        return wrapped || now.isBefore(until);
    }

    /**
     * 이미 담았으면 보내지 않는다. 상대가 먼저 담았고 짝 알림이 켜져 있으면 그 알림을
     * 이미 받았으니 또 보내지 않는다.
     */
    static Optional<PushMessages.Kind> dailyKind(
            boolean keptToday, boolean partnerKeptToday, boolean partnerPushOn) {
        if (keptToday) return Optional.empty();
        if (!partnerKeptToday) return Optional.of(PushMessages.Kind.DAILY);
        if (partnerPushOn) return Optional.empty();
        return Optional.of(PushMessages.Kind.DAILY_PARTNER_KEPT);
    }
}
