package app.dam.push;

import java.time.LocalTime;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 두 알림을 따로 켜고 끈다. 한꺼번에 켜면 어느 쪽이 효과를 냈는지 갈라 볼 수 없어서
 * 매일 알림을 먼저 켜고 몇 주 잰 뒤 짝 알림을 켠다.
 *
 * @param accessToken Expo 의 "보내려면 토큰 필요" 설정을 켰을 때만 넣는다. 비어 있으면 헤더를 안 붙인다.
 */
@ConfigurationProperties(prefix = "dam.push")
public record PushProperties(
        boolean dailyEnabled,
        boolean partnerEnabled,
        LocalTime defaultTime,
        String accessToken
) {
}
