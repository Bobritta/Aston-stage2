package userservice.kafka.publisher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import userservice.config.KafkaTopicConfig;
import userservice.mapper.UserEventMapper;
import userservice.model.UserEvent;
import userservice.model.UserEventDTO;
import userservice.model.UserEventType;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventKafkaPublisher {

    private final KafkaTemplate<String, UserEventDTO> kafkaTemplate;
    private final KafkaTopicConfig config;
    private final UserEventMapper mapper;

    public void publish(UserEvent event) {
        UserEventDTO dto = mapper.toDTO(event);
        String topic = config.getTopics().get(event.getEventType());

        try {
            // userId как ключ для сохранения порядка в партициях
            kafkaTemplate.send(topic, dto.userId().toString(), dto).get();
            log.info("Notification has been sent to topic {}, userid {}, has a {}", topic,  dto.userId(), event.getEventType());
        } catch (Exception e) {
            throw new RuntimeException("Kafka delivery failed", e);
        }
    }
}
