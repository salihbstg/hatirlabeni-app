package com.hatirlabeni.userservice.service.impl;

import com.hatirlabeni.userservice.dtos.feign.AuthUserResponse;
import com.hatirlabeni.userservice.dtos.user.CreateUserRequest;
import com.hatirlabeni.userservice.dtos.user.UserResponse;
import com.hatirlabeni.userservice.entity.User;
import com.hatirlabeni.userservice.enums.Role;
import com.hatirlabeni.userservice.exception.user.DuplicateUserException;
import com.hatirlabeni.userservice.exception.user.UserAuthenticationException;
import com.hatirlabeni.userservice.exception.user.UserNotFoundException;
import com.hatirlabeni.userservice.feign.AuthFeign;
import com.hatirlabeni.userservice.mapper.UserMapper;
import com.hatirlabeni.userservice.repository.UserRepository;
import com.hatirlabeni.userservice.security.SecurityContextHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthFeign authFeign;

    @Mock
    private SecurityContextHelper securityContextHelper;

    @InjectMocks
    private UserServiceImpl userService;

    private CreateUserRequest createRequest;
    private User user;
    private UserResponse userResponse;
    private AuthUserResponse authUserResponse;
    private UUID testUserId;
    private UUID testUuid;

    @BeforeEach
    void setUp() {
        testUuid = UUID.randomUUID();

        createRequest = new CreateUserRequest(
            testUuid,
            "Test",
            "User",
            "12345678901",
            "5555555555",
            LocalDate.of(2024, 1, 1)
        );

        user = new User();
        user.setId(1L);
        user.setUuid(testUuid);
        user.setFirstName("Test");
        user.setLastName("User");
        user.setNationalId("12345678901");
        user.setTelephone("5555555555");
        user.setBirthday(LocalDate.of(2024, 1, 1));
        user.setActive(true);
        user.setMailActivation(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userResponse = new UserResponse(
            1L,
            testUuid,
            "Test",
            "User",
            "12345678901",
            "5555555555",
            "Unknown",
            LocalDate.of(2024, 1, 1),
            true,
            LocalDateTime.now(),
            LocalDateTime.now(),
            false
        );

        authUserResponse = new AuthUserResponse(testUuid, "Test", "test@example.com", Role.USER);
    }

    @Test
    void testCreateUser_Success() {
        // Arrange
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(userResponse);
        when(securityContextHelper.getCurrentUser()).thenReturn(mock(com.hatirlabeni.userservice.dtos.user.CustomUserDetails.class));

        // Act
        UserResponse result = userService.createUser(createRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(userRepository).save(any(User.class));
        verify(securityContextHelper).getCurrentUser();
    }

    @Test
    void testCreateUser_DuplicateUserByNationalId() {
        // Arrange
        when(userRepository.save(any(User.class))).thenThrow(new DuplicateUserException("Duplicate national_id: 12345678901"));

        // Act & Assert
        assertThrows(DuplicateUserException.class, () -> userService.createUser(createRequest));
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testCreateUser_DuplicateUserByTelephone() {
        // Arrange
        when(userRepository.save(any(User.class))).thenThrow(new DuplicateUserException("Duplicate telephone: 5555555555"));

        // Act & Assert
        assertThrows(DuplicateUserException.class, () -> userService.createUser(createRequest));
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testCreateUser_WhenCurrentUserIsNull() {
        // Arrange
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(userResponse);
        when(securityContextHelper.getCurrentUser())
            .thenThrow(new UserAuthenticationException());

        // Act & Assert
        UserAuthenticationException exception = assertThrows(UserAuthenticationException.class, () -> userService.createUser(createRequest));
        verify(userRepository).save(any(User.class));
        verify(securityContextHelper).getCurrentUser();
    }

    @Test
    void testCreateUser_WhenUserMapperIsNull() {
        // Arrange
        UserMapper mockMapper = mock(UserMapper.class);
        doReturn(null).when(mockMapper).toResponse(any(User.class));

        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(null);
        when(securityContextHelper.getCurrentUser()).thenReturn(mock(com.hatirlabeni.userservice.dtos.user.CustomUserDetails.class));

        // Act & Assert
        assertThrows(NullPointerException.class, () -> userService.createUser(createRequest));
        verify(userRepository).save(any(User.class));
    }
}
