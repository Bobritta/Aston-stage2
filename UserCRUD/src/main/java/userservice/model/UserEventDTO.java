package userservice.model;

public record UserEventDTO(
        Long id,
        String userName,
        String email,
        UserEventType eventType
) {
}
