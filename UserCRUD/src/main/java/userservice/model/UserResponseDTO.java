package userservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "Информация о пользователе (ответ сервера)")
@Builder
public record UserResponseDTO(

        @Schema(description = "Уникальный идентификатор", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
        Long userId,

        @Schema(description = "Полное имя пользователя", example = "Иван Иванов")
        String name,

        @Schema(description = "Электронная почта", example = "ivan@example.com")
        String email,

        @Schema(description = "Возраст", example = "25")
        Integer age,

        @Schema(description = "Дата создания профиля", example = "2023-10-01T12:00:00", accessMode = Schema.AccessMode.READ_ONLY)
        String createdAt
) { }

