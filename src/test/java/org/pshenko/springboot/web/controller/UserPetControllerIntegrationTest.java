package org.pshenko.springboot.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.pshenko.springboot.repository.PetRepository;
import org.pshenko.springboot.repository.UserRepository;
import org.pshenko.springboot.service.PetService;
import org.pshenko.springboot.service.UserService;
import org.pshenko.springboot.web.dto.pet.CreatePetRequest;
import org.pshenko.springboot.web.dto.pet.PetResponse;
import org.pshenko.springboot.web.dto.user.CreateUserRequest;
import org.pshenko.springboot.web.dto.user.UserResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class UserPetControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private PetService petService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private JsonMapper jsonMapper;

    @BeforeEach
    void setUp() {
        petRepository.clear();
        userRepository.clear();
    }

    @Test
    void shouldCreateUserAndFindById() throws Exception {
        CreateUserRequest request = new CreateUserRequest(
            "Artyom",
            "artyom@gmail.com",
            23
        );

        String response = mockMvc.perform(
                post("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(request))
            )
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        UserResponse user = jsonMapper.readValue(response, UserResponse.class);
        mockMvc.perform(get("/users/" + user.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("artyom@gmail.com"));
    }

    @Test
    void shouldCreatePetWithValidOwnerId() throws Exception {
        UserResponse owner = userService.create(new CreateUserRequest(
            "Artyom",
            "artyom@gmail.com",
            23
        ));

        CreatePetRequest request = new CreatePetRequest(
            "Murzik",
            owner.id()
        );

        String response = mockMvc.perform(
                post("/pets")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(request))
            )
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        PetResponse pet = jsonMapper.readValue(response, PetResponse.class);
        mockMvc.perform(get("/users/" + pet.userId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Artyom"))
            .andExpect(jsonPath("$.email").value("artyom@gmail.com"));
    }

    @Test
    void shouldDeletePet() throws Exception {
        UserResponse owner = userService.create(new CreateUserRequest(
            "Artyom",
            "artyom@gmail.com",
            23
        ));

        PetResponse pet = petService.create(new CreatePetRequest(
            "Murzik",
            owner.id()
        ));

        mockMvc.perform(delete("/pets/" + pet.id()))
            .andExpect(status().isNoContent());

        String response = mockMvc.perform(get("/users/" + pet.userId()))
            .andReturn()
            .getResponse()
            .getContentAsString();

        UserResponse user = jsonMapper.readValue(response, UserResponse.class);
        assertThat(user.pets()).isEmpty();
    }

    @Test
    void shouldReturnBadRequestWhenUserAgeIsInvalid() throws Exception {
        CreateUserRequest request = new CreateUserRequest(
            "Artyom",
            "artyom_invalid@gmail.com",
            -5
        );

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {
        userService.create(new CreateUserRequest(
            "Artyom",
            "duplicate@gmail.com",
            23
        ));

        CreateUserRequest duplicateRequest = new CreateUserRequest(
            "Ivan",
            "duplicate@gmail.com",
            30
        );

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(duplicateRequest)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").isNotEmpty())
            .andExpect(jsonPath("$.detailedMessage").isNotEmpty())
            .andExpect(jsonPath("$.errorTime").isNotEmpty());
    }

    @Test
    void shouldReturnErrorWhenOwnerDoesNotExist() throws Exception {
        Long nonExistentOwnerId = 999L;

        CreatePetRequest request = new CreatePetRequest(
            "Murzik",
            nonExistentOwnerId
        );

        mockMvc.perform(post("/pets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").isNotEmpty())
            .andExpect(jsonPath("$.detailedMessage").isNotEmpty())
            .andExpect(jsonPath("$.errorTime").isNotEmpty());
    }
}