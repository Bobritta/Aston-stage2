package userservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import userservice.kafka.publisher.EventKafkaPublisher;
import userservice.model.UserEvent;
import userservice.model.UserEventStatus;
import userservice.repository.UserEventRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventService {
    private final UserEventRepository repository;
    private final EventKafkaPublisher publisher;

    @Transactional
    public void processPendingEvents() {
        List<UserEvent> events = repository.findAllByEventStatus(
                UserEventStatus.CREATED, PageRequest.of(0, 500));

        if (events.isEmpty()) return;

        List<Long> ids = events.stream().map(UserEvent::getId).toList();

//        events.forEach(publisher::publish);
        events.stream().map(event -> event.getUserName() + event.getEventType() + event.getEmail())
                .forEach(System.out::println);
        
        repository.updateStatusByIds(ids, UserEventStatus.SENT);
    }
}
