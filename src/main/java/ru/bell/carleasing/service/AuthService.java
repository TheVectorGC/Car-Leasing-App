package ru.bell.carleasing.service;

import ru.bell.carleasing.model.dto.request.AuthRequestDto;
import ru.bell.carleasing.model.dto.response.AuthResponseDto;

public interface AuthService {
    AuthResponseDto authenticate(AuthRequestDto authRequestDto);
}
