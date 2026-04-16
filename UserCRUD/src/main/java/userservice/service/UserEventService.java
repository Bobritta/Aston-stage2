package userservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import userservice.kafka.publisher.EventKafkaPublisher;
import userservice.model.UserEvent;
import userservice.model.UserEventStatus;
import userservice.repository.UserEventRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserEventService {
    private final UserEventRepository repository;
    private final EventKafkaPublisher publisher;

    @Transactional
    public void processPendingEvents() {
        List<UserEvent> events = repository.findAndLockEvents(500);

        if (events.isEmpty()) return;

        for (UserEvent event : events) {
            try {
                publisher.publish(event);
                repository.updateStatusById(event.getId(), UserEventStatus.SENT);
            } catch (Exception e) {
                log.error("Failed to publish event {}: {}", event.getId(), e.getMessage());
                //Если ошибка — возвращаем в CREATED, чтобы попробовать позже
                repository.updateStatusById(event.getId(), UserEventStatus.CREATED);
            }
        }
    }
}
