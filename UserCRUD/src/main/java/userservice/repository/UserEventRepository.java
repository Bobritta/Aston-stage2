package userservice.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import userservice.model.UserEvent;
import userservice.model.UserEventStatus;

import java.util.List;

@Repository
public interface UserEventRepository extends JpaRepository<UserEvent, Long> {

    @Query(value = """
        UPDATE user_events 
        SET event_status = 'LOCKED' 
        WHERE id IN (
            SELECT id FROM user_events 
            WHERE event_status = 'CREATED' 
            ORDER BY id ASC 
            LIMIT :limit 
            FOR UPDATE SKIP LOCKED
        ) RETURNING *
        """, nativeQuery = true)
    List<UserEvent> findAndLockEvents(@Param("limit") int limit);

    @Modifying
    @Query("UPDATE UserEvent e SET e.eventStatus = :newStatus WHERE e.id = :id")
    void updateStatusById(@Param("id") Long id, @Param("newStatus") UserEventStatus newStatus);
}

