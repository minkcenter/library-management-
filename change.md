# CHANGE.md

## [User Management] - Complete User CRUD

### 1. Overview
Completed the core User Management functionality for the Library Management System using Spring Boot, Spring Data JPA, Hibernate and MySQL.

### 2. Database Changes
- Standardized the `users` table structure.
- Separated `username` (login identifier) and `full_name` (display name).
- Removed the redundant `user_name` column.
- Added a UNIQUE constraint to `username`.
- Fixed existing user records with empty usernames.
- Maintained the relationship between `User` and `Loan`.

### 3. User Entity
- Standardized user attributes:
    - `id`
    - `username`
    - `fullName`
    - `dateOfBirth`
- Configured JPA column mappings and constraints.
- Maintained the One-to-Many relationship with `Loan`.

### 4. DTO and Validation
- Implemented request DTOs:
    - `UserRequest`
    - `UserUpdateRequest`
    - `UserPatchRequest`
- Implemented `UserResponse`.
- Added input validation:
    - Username must not be blank.
    - Username length is limited to 50 characters.
    - Username supports letters, numbers, underscores and dots.
    - Full name must not be blank.
    - Full name length is limited to 100 characters.
    - Date of birth must be in the past.

### 5. Repository
- Implemented database access using `JpaRepository`.
- Added username lookup with case-insensitive matching.
- Added case-insensitive username existence checking.

### 6. Service Layer
- Implemented business logic for:
    - Retrieving all users.
    - Retrieving a user by ID.
    - Searching users by username.
    - Creating users.
    - Updating users (PUT).
    - Partially updating users (PATCH).
    - Deleting users.
- Added duplicate username validation.
- Added user existence validation.
- Added protection against deleting users who have loan records.

### 7. Controller Layer
Implemented REST API endpoints:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| GET | `/api/users/search?username=` | Search by username |
| POST | `/api/users` | Create a user |
| PUT | `/api/users/{id}` | Update a user |
| PATCH | `/api/users/{id}` | Partially update a user |
| DELETE | `/api/users/{id}` | Delete a user |

### 8. Testing
- Tested user creation.
- Tested duplicate username validation.
- Tested empty username validation.
- Verified database username uniqueness.
- Verified User CRUD endpoints.

### 9. Next Steps
- Complete Loan Management.
- Implement borrowing and returning business logic.
- Review Book Management.
- Integrate JWT authentication and authorization.