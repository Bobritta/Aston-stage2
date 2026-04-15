package userservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import userservice.model.UserEvent;
import userservice.model.UserEventDTO;
import userservice.model.UserEventType;
import userservice.model.UserResponseDTO;

@Mapper(componentModel = "spring")
public interface UserEventMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "eventType", source = "type")
    @Mapping(target = "userId", source = "responseDTO.userId")
    @Mapping(target = "userName", source = "responseDTO.name")
    @Mapping(target = "email", source = "responseDTO.email")
    @Mapping(target = "eventStatus", constant = "CREATED")
    @Mapping(target = "createdAt", ignore = true)
    UserEvent responseDTOtoEvent(UserEventType type, UserResponseDTO responseDTO);

    UserEventDTO toDTO(UserEvent userEvent);
}
