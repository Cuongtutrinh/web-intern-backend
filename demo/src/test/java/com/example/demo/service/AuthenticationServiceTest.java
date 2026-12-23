package com.example.demo.service;

import com.example.demo.dto.request.AuthenticationRequest;
import com.example.demo.dto.request.IntrospectRequest;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    private static final String KEY = "a".repeat(64);

    @Mock
    UserRepository userRepository;

    AuthenticationService service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationService(userRepository);
        ReflectionTestUtils.setField(service, "SIGNER_KEY", KEY);
    }

    @Test
    void validCredentialsReturnTokenWithUsernameAndRole() throws Exception {
        givenUser("lan", "secret123");

        String token = service.authenticate(login("lan", "secret123")).getToken();

        var claims = SignedJWT.parse(token).getJWTClaimsSet();
        assertThat(claims.getSubject()).isEqualTo("lan");
        assertThat(claims.getStringClaim("scope")).isEqualTo("USER");
        assertThat(service.introspect(new IntrospectRequest(token)).isValid()).isTrue();
    }

    @Test
    void wrongPasswordIsRejected() {
        givenUser("lan", "secret123");

        assertThatThrownBy(() -> service.authenticate(login("lan", "wrong")))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void unknownUserIsRejected() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.authenticate(login("ghost", "secret123")))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void tokenSignedWithAnotherKeyIsInvalid() throws Exception {
        givenUser("lan", "secret123");
        String token = service.authenticate(login("lan", "secret123")).getToken();

        ReflectionTestUtils.setField(service, "SIGNER_KEY", "b".repeat(64));

        assertThat(service.introspect(new IntrospectRequest(token)).isValid()).isFalse();
    }

    private void givenUser(String username, String password) {
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(User.builder()
                .username(username)
                .password(new BCryptPasswordEncoder(4).encode(password))
                .roles(Set.of("USER"))
                .build()));
    }

    private static AuthenticationRequest login(String username, String password) {
        return new AuthenticationRequest(username, password);
    }
}
