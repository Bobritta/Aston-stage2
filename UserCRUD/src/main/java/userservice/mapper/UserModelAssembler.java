package userservice.mapper;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.stereotype.Component;
import userservice.controller.UserController;
import userservice.model.UserResponseDTO;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.afford;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UserModelAssembler {

    public EntityModel<UserResponseDTO> toModel(UserResponseDTO dto) {
        Link selfLink = linkTo(methodOn(UserController.class).getById(dto.userId()))
                .withSelfRel()
                .andAffordance(afford(methodOn(UserController.class).update(dto.userId(),null)))
                .andAffordance(afford(methodOn(UserController.class).delete(dto.userId())));

        return EntityModel.of(dto,
                selfLink,
                linkTo(methodOn(UserController.class).update(dto.userId(),null)).withRel("update"),
                linkTo(methodOn(UserController.class).delete(dto.userId())).withRel("delete"),
                linkTo(methodOn(UserController.class).getAll()).withRel("collection")
        );
    }
}
