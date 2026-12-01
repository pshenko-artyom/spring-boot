package org.pshenko.springboot.web.controller;

import jakarta.validation.Valid;
import org.pshenko.springboot.service.PetService;
import org.pshenko.springboot.web.dto.pet.CreatePetRequest;
import org.pshenko.springboot.web.dto.pet.PetResponse;
import org.pshenko.springboot.web.dto.pet.UpdatePetRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pets")
public class PetController {
    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    public ResponseEntity<PetResponse> create(
        @RequestBody @Valid CreatePetRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(petService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetResponse> getPetById(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(petService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetResponse> updatePetById(
        @PathVariable Long id,
        @RequestBody @Valid UpdatePetRequest request
    ) {
        return ResponseEntity.ok(petService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePetById(
        @PathVariable Long id
    ) {
        petService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
