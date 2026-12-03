package app.dam.push;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class RemindersTest {

    private static final LocalTime NINE_PM = LocalTime.of(21, 0);

    @Test
    void 정한_시각_전에는_보내지_않는다() {
        assertThat(Reminders.isDue(NINE_PM, LocalTime.of(20, 59))).isFalse();
    }

    @Test
    void 정한_시각부터_보낸다() {
        assertThat(Reminders.isDue(NINE_PM, NINE_PM)).isTrue();
    }

    @Test
    void 서버가_잠깐_멈췄어도_두_시간_안이면_늦게라도_보낸다() {
        assertThat(Reminders.isDue(NINE_PM, LocalTime.of(22, 59))).isTrue();
    }

    @Test
    void 두_시간이_지나면_엉뚱한_때라_건너뛴다() {
        assertThat(Reminders.isDue(LocalTime.of(9, 0), LocalTime.of(11, 0))).isFalse();
    }

    @Test
    void 자정_가까운_시각은_그날_자정까지_본다() {
        LocalTime late = LocalTime.of(23, 30);
        assertThat(Reminders.isDue(late, LocalTime.of(23, 59))).isTrue();
        assertThat(Reminders.isDue(late, LocalTime.of(0, 30))).isFalse();
    }

    @Test
    void 이미_담았으면_보내지_않는다() {
        assertThat(Reminders.dailyKind(true, false, false)).isEmpty();
    }

    @Test
    void 둘_다_안_담았으면_기본_문구() {
        assertThat(Reminders.dailyKind(false, false, true)).contains(PushMessages.Kind.DAILY);
    }

    @Test
    void 상대만_담았고_짝_알림이_꺼져_있으면_내_차례라고_알린다() {
        assertThat(Reminders.dailyKind(false, true, false)).contains(PushMessages.Kind.DAILY_PARTNER_KEPT);
    }

    @Test
    void 상대만_담았고_짝_알림이_켜져_있으면_이미_받았으니_또_보내지_않는다() {
        assertThat(Reminders.dailyKind(false, true, true)).isEmpty();
    }
}
