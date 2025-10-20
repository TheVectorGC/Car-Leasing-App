package ru.bell.carleasing.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import ru.bell.carleasing.model.dto.request.AuthRequestDto;
import ru.bell.carleasing.model.dto.response.AuthResponseDto;
import ru.bell.carleasing.service.AuthService;
import ru.bell.carleasing.util.JwtTokenUtil;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;
    @Lazy
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponseDto authenticate(AuthRequestDto authRequestDto) {
        log.info("Attempting to authenticate user: {}", authRequestDto.username());

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(authRequestDto.username(), authRequestDto.password())
        );

        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequestDto.username());
        final String token = jwtTokenUtil.generateToken(userDetails);

        log.info("User {} successfully authenticated, token generated", authRequestDto.username());

        return new AuthResponseDto(token, "Bearer");
    }
}