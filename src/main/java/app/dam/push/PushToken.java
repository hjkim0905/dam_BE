package app.dam.push;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** 한 사람이 기기를 여러 대 쓸 수 있어서 사람이 아니라 기기마다 한 줄이다. */
@Entity
@Table(name = "push_tokens")
public class PushToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String token;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected PushToken() {
    }

    PushToken(Long userId, String token) {
        this.userId = userId;
        this.token = token;
        this.updatedAt = LocalDateTime.now();
    }

    /** 같은 기기로 다른 계정에 로그인하면 알림도 그 계정을 따라가야 한다. */
    void belongTo(Long userId) {
        this.userId = userId;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getUserId() {
        return userId;
    }

    public String getToken() {
        return token;
    }
}
