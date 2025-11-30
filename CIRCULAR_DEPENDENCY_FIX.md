# Circular Dependency Fix - Updated

## Problem

The application was experiencing a `StackOverflowError` due to a circular dependency issue in the authentication
process. The stack trace showed infinite recursion in the `AuthenticationManager.authenticate()` method, indicating a
circular reference in the Spring Security configuration.

### Root Cause

The main issues were:

1. **Multiple UserDetailsService implementations**: Both `UserService` and `CustomUserDetailsService` implemented
   `UserDetailsService`
2. **Circular dependencies in SecurityConfig**: The configuration was trying to inject both services
3. **Authentication loop**: The security configuration was creating a circular reference in the authentication chain

## Solution Implemented

### 1. Separated UserDetailsService Responsibilities

- **Removed `UserDetailsService` implementation from `UserService`**
    - `UserService` now only handles user registration and management
    - No longer implements `UserDetailsService` interface
    - Removed `loadUserByUsername()` method

- **Made `CustomUserDetailsService` the single UserDetailsService**
    - Only `CustomUserDetailsService` implements `UserDetailsService`
    - Handles all authentication-related user loading
    - Focused responsibility on authentication only

### 2. Fixed SecurityConfig Dependencies

- **Removed duplicate UserDetailsService injection**
    - Only injects `CustomUserDetailsService` (not both services)
    - Removed `UserService` dependency from SecurityConfig
    - Added proper `DaoAuthenticationProvider` configuration

- **Updated JwtAuthFilter**
    - Removed `UserService` dependency
    - Uses only `CustomUserDetailsService` for user loading
    - Simplified constructor with fewer dependencies

### 3. Added Proper Authentication Provider

- **Added `DaoAuthenticationProvider` bean**
    - Explicitly configures authentication provider
    - Sets `CustomUserDetailsService` as the user details service
    - Sets `PasswordEncoder` for password verification
    - Prevents circular reference in authentication chain

### 4. Maintained PasswordEncoder Separation

- **PasswordEncoder remains in separate `PasswordConfig`**
    - Prevents circular dependency between SecurityConfig and UserService
    - `UserService` uses PasswordEncoder for registration
    - SecurityConfig uses PasswordEncoder for authentication

## Files Changed

1. **src/main/java/com/example/expensetracker/service/UserService.java**
    - Removed `UserDetailsService` implementation
    - Removed `loadUserByUsername()` method
    - Focused on user registration and management only

2. **src/main/java/com/example/expensetracker/config/SecurityConfig.java**
    - Removed `UserService` dependency
    - Added `DaoAuthenticationProvider` bean
    - Simplified dependencies to only necessary services

3. **src/main/java/com/example/expensetracker/config/JwtAuthFilter.java**
    - Removed `UserService` dependency
    - Uses only `CustomUserDetailsService` for user loading
    - Simplified constructor

4. **src/main/java/com/example/expensetracker/config/PasswordConfig.java** (Existing)
    - Contains `PasswordEncoder` bean definition
    - Prevents circular dependencies

## Dependency Flow After Fix

```
SecurityConfig → CustomUserDetailsService (no cycle)
SecurityConfig → PasswordEncoder (from PasswordConfig)
UserService → PasswordEncoder (from PasswordConfig)
CustomUserDetailsService → UserRepository only
JwtAuthFilter → CustomUserDetailsService only
```

## Key Changes Summary

- **Single UserDetailsService**: Only `CustomUserDetailsService` implements `UserDetailsService`
- **Clear separation of concerns**: `UserService` for registration, `CustomUserDetailsService` for authentication
- **Proper authentication provider**: Explicit `DaoAuthenticationProvider` configuration
- **No circular references**: Each service has clear, non-circular dependencies

## Testing

The fix resolves the `StackOverflowError` in authentication. The application should now:

1. Start without circular dependency errors
2. Handle login requests without infinite recursion
3. Properly authenticate users through the single UserDetailsService

## Verification

To verify the fix works:

1. Start the application: Should start without errors
2. Test login endpoint: `POST /api/auth/login` should work without StackOverflow
3. Test registration: `POST /api/auth/register` should work with email support
4. Check logs: No circular dependency warnings should appear