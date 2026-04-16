package userservice.kafka.publisher;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import userservice.mapper.UserEventMapper;
import userservice.model.UserEvent;
import userservice.model.UserEventDTO;
import userservice.model.UserEventType;

@Component
@RequiredArgsConstructor
public class EventKafkaPublisher {

    private final KafkaTemplate<String, UserEventDTO> kafkaTemplate;
    private final UserEventMapper mapper;

    public void publish(UserEvent event) {
        UserEventDTO dto = mapper.toDTO(event);
        String topic = determineTopic(event.getEventType());

        try {
            // userId как ключ для сохранения порядка в партициях
            kafkaTemplate.send(topic, dto.userId().toString(), dto).get();
        } catch (Exception e) {
            throw new RuntimeException("Kafka delivery failed", e);
        }
    }

    private String determineTopic(UserEventType type) {
        return switch (type) {
            case REGISTRATION -> "user-created";
            case UPDATE, DELETING -> "user-updated";
        };
    }
}
