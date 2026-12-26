
package com.example.library.library.service;

import com.example.library.library.DTO.Request.UserPatchRequest;
import com.example.library.library.DTO.Request.UserRequest;
import com.example.library.library.DTO.Request.UserUpdateRequest;
import com.example.library.library.DTO.Response.UserResponse;
import com.example.library.library.entity.User;
import com.example.library.library.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;

    // GET: Get all users
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET: Get user by ID
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = findUserById(id);
        return mapToResponse(user);
    }

    // GET: Search user by username
    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with username: " + username
                ));

        return mapToResponse(user);
    }

    // POST: Create user
    public UserResponse createUser(UserRequest request) {

        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        User user = new User();
        user.setUsername(request.username());
        user.setFullName(request.fullName());
        user.setDateOfBirth(request.dateOfBirth());

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    // PUT: Update all user information
    public UserResponse updateUser(Long id, UserUpdateRequest request) {

        User user = findUserById(id);

        if (!user.getUsername().equalsIgnoreCase(request.username())
                && userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        user.setUsername(request.username());
        user.setFullName(request.fullName());
        user.setDateOfBirth(request.dateOfBirth());

        User updatedUser = userRepository.save(user);

        return mapToResponse(updatedUser);
    }

    // PATCH: Update selected user information
    public UserResponse patchUser(Long id, UserPatchRequest request) {

        User user = findUserById(id);

        if (request.username() != null) {

            if (!user.getUsername().equalsIgnoreCase(request.username())
                    && userRepository.existsByUsernameIgnoreCase(request.username())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Username already exists"
                );
            }

            user.setUsername(request.username());
        }

        if (request.fullName() != null) {
            user.setFullName(request.fullName());
        }

        if (request.dateOfBirth() != null) {
            user.setDateOfBirth(request.dateOfBirth());
        }

        User updatedUser = userRepository.save(user);

        return mapToResponse(updatedUser);
    }

    // DELETE: Delete user
    public void deleteUser(Long id) {

        User user = findUserById(id);

        if (user.getLoans() != null && !user.getLoans().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete user because this user has loan records"
            );
        }

        userRepository.delete(user);
    }

    // Find user or throw 404
    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with ID: " + id
                ));
    }

    // Convert Entity to Response DTO
    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getDateOfBirth()
        );
    }
}
