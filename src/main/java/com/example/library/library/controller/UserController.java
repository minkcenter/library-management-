
package com.example.library.library.controller;

import com.example.library.library.DTO.Request.UserPatchRequest;
import com.example.library.library.DTO.Request.UserRequest;
import com.example.library.library.DTO.Request.UserUpdateRequest;
import com.example.library.library.DTO.Response.UserResponse;
import com.example.library.library.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    // GET: Get all users
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // GET: Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // GET: Search user by username
    @GetMapping("/search")
    public ResponseEntity<UserResponse> getUserByUserName(
            @RequestParam
            @NotBlank(message = "Username must not be blank")
            String username
    ) {
        return ResponseEntity.ok(
                userService.getUserByUsername(username)
        );
    }

    // POST: Create user
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserRequest request
    ) {
        UserResponse response = userService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // PUT: Update all user information
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        return ResponseEntity.ok(
                userService.updateUser(id, request)
        );
    }

    // PATCH: Update selected user information
    @PatchMapping("/{id}")
    public ResponseEntity<UserResponse> patchUser(
            @PathVariable Long id,
            @Valid @RequestBody UserPatchRequest request
    ) {
        return ResponseEntity.ok(
                userService.patchUser(id, request)
        );
    }

    // DELETE: Delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id
    ) {
        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}
