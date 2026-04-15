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

    List<UserEvent> findAllByEventStatus(UserEventStatus status, Pageable pageable);

    @Modifying
    @Query("UPDATE UserEvent e SET e.eventStatus = :newStatus WHERE e.id IN :ids")
    void updateStatusByIds(@Param("ids") List<Long> ids, @Param("newStatus") UserEventStatus newStatus);
}
