package userservice.kafka.publisher;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import userservice.model.UserEvent;

@Service
@RequiredArgsConstructor
public class EventKafkaPublisher {

//    private final KafkaTemplate<String, Object> kafkaTemplate;
//
//    public void publish(UserEvent event) {
//        // todo: добавить специфичную логику: выбор топика, ключа, логирование
//        kafkaTemplate.send("user-events-topic", event.getId().toString(), event);
//    }
}