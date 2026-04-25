package userservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import userservice.model.UserEventType;

import java.util.Map;

@ConfigurationProperties(prefix = "spring.kafka")
@Getter
@Setter
public class KafkaTopicConfig {
    private Map<UserEventType, String> topics;
}
