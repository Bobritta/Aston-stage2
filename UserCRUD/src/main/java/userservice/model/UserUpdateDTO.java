package userservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Schema(description = "Данные для обновления пользователя")
@Builder
public record UserUpdateDTO(
        @Schema(description = "Полное имя", example = "Иван Иванов")
        @NotBlank String name,

        @Schema(description = "Email адрес", example = "ivan@example.com")
        @Email String email,

        @Schema(description = "Возраст", example = "25")
        @Min(0) Integer age) {

}
