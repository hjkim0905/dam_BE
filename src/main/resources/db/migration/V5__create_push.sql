-- 탈퇴하면 계정 행과 함께 사라져야 하는 것들이라 ON DELETE CASCADE 로 묶는다.

CREATE TABLE push_tokens (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    token      VARCHAR(255) NOT NULL,
    updated_at DATETIME     NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_push_tokens_token (token),
    KEY ix_push_tokens_user (user_id),
    CONSTRAINT fk_push_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE notification_settings (
    user_id         BIGINT      NOT NULL,
    daily_enabled   BOOLEAN     NOT NULL,
    daily_time      TIME        NOT NULL,
    partner_enabled BOOLEAN     NOT NULL,
    zone            VARCHAR(64) NOT NULL,
    lang            VARCHAR(8)  NOT NULL,
    updated_at      DATETIME    NOT NULL,
    PRIMARY KEY (user_id),
    KEY ix_notification_settings_daily (daily_enabled),
    CONSTRAINT fk_notification_settings_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 하루에 같은 종류는 한 번만 보낸다. 유니크 키가 중복 발송을 막고, 보낸 시각은
-- "알림 받고 몇 분 안에 담았나"를 재는 기준이 된다.
CREATE TABLE notification_logs (
    id      BIGINT      NOT NULL AUTO_INCREMENT,
    user_id BIGINT      NOT NULL,
    kind    VARCHAR(16) NOT NULL,
    sent_on DATE        NOT NULL,
    sent_at DATETIME    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_notification_logs_day (user_id, kind, sent_on),
    CONSTRAINT fk_notification_logs_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
