package app.dam.entry;

import java.time.LocalDate;
import java.time.ZoneId;

/** 새 하루를 처음 담았다. 저장이 커밋된 뒤에 듣는 쪽이 알림을 보낸다. */
public record EntryKept(Long userId, LocalDate date, ZoneId zone) {
}
