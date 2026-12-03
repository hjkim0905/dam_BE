package app.dam.push;

import app.dam.error.ApiException;
import app.dam.error.ErrorCode;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 기기 토큰과 알림 설정. 실제로 보내는 일은 PushNotifier 가 한다. */
@Service
public class PushService {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final PushTokenRepository tokens;
    private final NotificationSettingRepository settings;
    private final PushProperties properties;

    PushService(PushTokenRepository tokens, NotificationSettingRepository settings, PushProperties properties) {
        this.tokens = tokens;
        this.settings = settings;
        this.properties = properties;
    }

    /** 처음 허용한 사람은 매일 알림과 짝 알림을 둘 다 켠 채로 시작한다. 끄는 것은 설정에서. */
    @Transactional
    public void register(Long userId, PushDto.Register request, ZoneId zone) {
        tokens.findByToken(request.token()).ifPresentOrElse(
                found -> found.belongTo(userId),
                () -> tokens.save(new PushToken(userId, request.token())));

        settings.findById(userId).ifPresentOrElse(
                found -> found.locate(zone, request.lang()),
                () -> settings.save(new NotificationSetting(userId, defaultTime(), zone, request.lang())));
    }

    /** 로그아웃할 때 부른다. 남의 토큰은 지우지 않는다. */
    @Transactional
    public void unregister(Long userId, String token) {
        tokens.findByToken(token)
                .filter(found -> found.getUserId().equals(userId))
                .ifPresent(tokens::delete);
    }

    @Transactional(readOnly = true)
    public PushDto.Settings settingsOf(Long userId) {
        return settings.findById(userId)
                .map(found -> new PushDto.Settings(
                        true, found.isDailyEnabled(), found.getDailyTime().format(HH_MM), found.isPartnerEnabled()))
                .orElseGet(() -> new PushDto.Settings(false, true, defaultTime().format(HH_MM), true));
    }

    @Transactional
    public PushDto.Settings change(Long userId, PushDto.Change request) {
        NotificationSetting found = settings.findById(userId)
                .orElseThrow(() -> ApiException.of(ErrorCode.PUSH_NOT_REGISTERED));
        LocalTime time = request.dailyTime() == null ? null : LocalTime.parse(request.dailyTime(), HH_MM);
        found.change(request.dailyEnabled(), time, request.partnerEnabled());
        return settingsOf(userId);
    }

    private LocalTime defaultTime() {
        return properties.defaultTime() == null ? LocalTime.of(21, 0) : properties.defaultTime();
    }
}
