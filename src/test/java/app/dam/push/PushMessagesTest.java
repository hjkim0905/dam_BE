package app.dam.push;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PushMessagesTest {

    @Test
    void 받침에_따라_조사가_바뀐다() {
        assertThat(PushMessages.body(PushMessages.Kind.PARTNER, "ko", "현중")).startsWith("현중이 ");
        assertThat(PushMessages.body(PushMessages.Kind.PARTNER, "ko", "현지")).startsWith("현지가 ");
        assertThat(PushMessages.body(PushMessages.Kind.DAILY_PARTNER_KEPT, "ko", "현중")).startsWith("현중은 ");
        assertThat(PushMessages.body(PushMessages.Kind.DAILY, "ko", "현지")).contains("현지와 한 장씩");
    }

    @Test
    void 이름이_없으면_상대라고_부른다() {
        assertThat(PushMessages.body(PushMessages.Kind.PARTNER, "ko", null)).startsWith("상대가 ");
        assertThat(PushMessages.body(PushMessages.Kind.DAILY, "ko", null)).doesNotContain("null");
    }

    @Test
    void 영문_이름은_받침이_없는_것으로_본다() {
        assertThat(PushMessages.body(PushMessages.Kind.PARTNER, "ko", "Ann")).startsWith("Ann가 ");
    }

    @Test
    void 언어마다_문구가_있다() {
        assertThat(PushMessages.body(PushMessages.Kind.PARTNER, "en", "Hyunji")).isEqualTo("Hyunji just kept today 💌 Come see the color!");
        assertThat(PushMessages.body(PushMessages.Kind.PARTNER, "ja", "ヒョンジ")).startsWith("ヒョンジさんが");
    }

    @Test
    void 지워진_앱의_토큰만_골라낸다() {
        var response = new ExpoPush.Response(List.of(
                new ExpoPush.Ticket("ok", null, null),
                new ExpoPush.Ticket("error", "gone", Map.of("error", "DeviceNotRegistered")),
                new ExpoPush.Ticket("error", "slow", Map.of("error", "MessageRateExceeded"))));
        assertThat(ExpoPush.deadTokens(List.of("a", "b", "c"), response)).containsExactly("b");
    }
}
