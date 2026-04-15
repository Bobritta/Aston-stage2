package userservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "user_events")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class UserEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "userEvent_seq")
    @Column(name = "id")
    private Long id;

    @Column(name = "userId")
    Long userId;

    @Column(name = "userName", nullable = false)
    String userName;

    @Column(name = "email")
    String email;

    @Column(name = "eventType", updatable = false, nullable = false)
    UserEventType eventType;

    @Column(name = "eventStatus", nullable = false)
    UserEventStatus eventStatus;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;
}
