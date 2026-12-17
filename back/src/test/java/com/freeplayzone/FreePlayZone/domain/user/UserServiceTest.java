package com.freeplayzone.FreePlayZone.domain.user;

import com.freeplayzone.FreePlayZone.dto.LoginRequestDTO;
import com.freeplayzone.FreePlayZone.dto.RegisterRequestDTO;
import com.freeplayzone.FreePlayZone.dto.loginResponseDTO;
import com.freeplayzone.FreePlayZone.infra.security.TokenService;
import com.freeplayzone.FreePlayZone.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private TokenService tokenService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void register_ShouldEncodePasswordAndReturnToken_WhenEmailIsNew() {
        RegisterRequestDTO req = new RegisterRequestDTO("Tácio", "tacio@email.com", "123456");
        when(userRepository.findByEmail("tacio@email.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456")).thenReturn("hashed_pwd");
        when(tokenService.generateToken(any(User.class))).thenReturn("jwt-token");

        loginResponseDTO res = userService.register(req);

        assertEquals("tacio@email.com", res.name());
        assertEquals("jwt-token", res.token());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenEmailAlreadyExists() {
        RegisterRequestDTO req = new RegisterRequestDTO("Tácio", "tacio@email.com", "123456");
        when(userRepository.findByEmail("tacio@email.com")).thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> userService.register(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_ShouldReturnToken_WhenCredentialsAreValid() {
        User user = new User(1L, "Tácio", "tacio@email.com", "hashed_pwd");
        when(userRepository.findByEmail("tacio@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "hashed_pwd")).thenReturn(true);
        when(tokenService.generateToken(user)).thenReturn("jwt-token");

        loginResponseDTO res = userService.login(new LoginRequestDTO("tacio@email.com", "123456"));

        assertEquals("Tácio", res.name());
        assertEquals("jwt-token", res.token());
    }

    @Test
    void login_ShouldThrowException_WhenPasswordIsInvalid() {
        User user = new User(1L, "Tácio", "tacio@email.com", "hashed_pwd");
        when(userRepository.findByEmail("tacio@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed_pwd")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> userService.login(new LoginRequestDTO("tacio@email.com", "wrong")));
    }

    @Test
    void login_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findByEmail("missing@email.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> userService.login(new LoginRequestDTO("missing@email.com", "123456")));
    }
}
