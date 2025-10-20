package ru.bell.carleasing.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.bell.carleasing.model.dto.request.AuthRequestDto;
import ru.bell.carleasing.model.dto.response.AuthResponseDto;
import ru.bell.carleasing.service.AuthService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "APIs for user authentication and token management")
public class AuthController {

    private final AuthService authService;

    @Operation(
        summary = "Authenticate user",
        description = "Returns JWT token for accessing protected endpoints"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Successful authentication",
        content = @Content(schema = @Schema(implementation = AuthResponseDto.class))
    )
    @ApiResponse(
        responseCode = "401",
        description = "Invalid credentials"
    )
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody AuthRequestDto authRequestDto) {
        log.info("Authentication request for user: {}", authRequestDto.username());
        return ResponseEntity.ok(authService.authenticate(authRequestDto));
    }
}