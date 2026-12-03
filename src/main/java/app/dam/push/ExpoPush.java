package app.dam.push;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Expo 푸시 서비스로 보낸다. APNs 인증서와 개발/운영 환경 구분을 Expo 가 맡아서
 * 서버는 HTTPS 요청 하나만 보내면 된다.
 */
@Component
class ExpoPush {

    private static final Logger log = LoggerFactory.getLogger(ExpoPush.class);
    private static final String SEND = "https://exp.host/--/api/v2/push/send";

    private final RestClient http;

    ExpoPush(PushProperties properties) {
        RestClient.Builder builder = RestClient.builder();
        String token = properties.accessToken();
        if (token != null && !token.isBlank()) {
            builder.defaultHeader("Authorization", "Bearer " + token);
        }
        this.http = builder.build();
    }

    record Ticket(String status, String message, Map<String, Object> details) {
    }

    record Response(List<Ticket> data) {
    }

    /**
     * 보내고, 지워진 앱의 토큰을 돌려준다. 보내기가 실패해도 예외를 올리지 않는다.
     * 알림 하나 못 간 것으로 기록 저장이나 스케줄러가 멈추면 안 된다.
     *
     * ponytail: 한 번에 100개까지라 그 이상은 나눠야 한다. 지금 사용자 수로는 닿지 않는다.
     * 발송 영수증(receipts)도 아직 확인하지 않는다. 즉시 돌아오는 DeviceNotRegistered 만 정리한다.
     */
    List<String> send(List<String> tokens, String title, String body, String kind) {
        if (tokens.isEmpty()) return List.of();

        List<Map<String, Object>> messages = tokens.stream()
                .map(to -> Map.<String, Object>of(
                        "to", to, "title", title, "body", body,
                        "sound", "default", "data", Map.of("kind", kind)))
                .toList();
        try {
            Response response = http.post().uri(SEND)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(messages)
                    .retrieve()
                    .body(Response.class);
            return deadTokens(tokens, response);
        } catch (RestClientException e) {
            log.warn("푸시를 보내지 못했다 kind={} count={}", kind, tokens.size(), e);
            return List.of();
        }
    }

    /** 응답의 티켓은 보낸 순서와 같다. */
    static List<String> deadTokens(List<String> tokens, Response response) {
        if (response == null || response.data() == null) return List.of();
        List<String> dead = new ArrayList<>();
        for (int i = 0; i < Math.min(tokens.size(), response.data().size()); i++) {
            Ticket ticket = response.data().get(i);
            if (!"error".equals(ticket.status())) continue;
            Object error = ticket.details() == null ? null : ticket.details().get("error");
            if ("DeviceNotRegistered".equals(error)) {
                dead.add(tokens.get(i));
            } else {
                log.warn("푸시 티켓 오류 error={} message={}", error, ticket.message());
            }
        }
        return dead;
    }
}
