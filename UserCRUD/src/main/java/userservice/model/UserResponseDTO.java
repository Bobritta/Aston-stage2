package userservice.model;

import lombok.Builder;

@Builder
public record UserResponseDTO(
        Long userId,
        String name,
        String email,
        Integer age,
        String createdAt
) {
}
