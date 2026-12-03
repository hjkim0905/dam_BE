package app.dam.push;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class PushDto {

    private PushDto() {
    }

    /** 앱을 열 때마다 보낸다. 토큰은 바뀔 수 있고, 시간대와 언어도 따라간다. */
    public record Register(
            @NotBlank @Size(max = 255) @Pattern(regexp = "^Expo(nent)?PushToken\\[.+]$") String token,
            @NotBlank @Pattern(regexp = "ko|en|ja") String lang
    ) {
    }

    public record Unregister(@NotBlank @Size(max = 255) String token) {
    }

    /** registered 가 false 면 이 사람은 알림을 허용한 적이 없다. 나머지 값은 기본값이다. */
    public record Settings(boolean registered, boolean dailyEnabled, String dailyTime, boolean partnerEnabled) {
    }

    /** 바꿀 것만 보낸다. dailyTime 은 그 사람이 선 자리의 HH:mm 이다. */
    public record Change(
            Boolean dailyEnabled,
            @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$") String dailyTime,
            Boolean partnerEnabled
    ) {
    }
}
