package org.pshenko.springboot.web.controller;

import org.junit.jupiter.api.Test;
import org.pshenko.springboot.model.Pet;
import org.pshenko.springboot.model.User;
import org.pshenko.springboot.service.UserService;
import org.pshenko.springboot.web.dto.pet.CreatePetRequest;
import org.pshenko.springboot.web.dto.user.CreateUserRequest;
import org.pshenko.springboot.web.dto.user.UserResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private JsonMapper jsonMapper;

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

        User user = jsonMapper.readValue(response, User.class);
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

        Pet pet = jsonMapper.readValue(response, Pet.class);
        mockMvc.perform(get("/users/" + pet.userId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Artyom"))
            .andExpect(jsonPath("$.email").value("artyom@gmail.com"));
    }
}