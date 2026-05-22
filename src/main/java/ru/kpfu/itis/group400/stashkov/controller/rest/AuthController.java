//package ru.kpfu.itis.group400.stashkov.controller.rest;
//
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import ru.kpfu.itis.group400.stashkov.api.generated.api.AuthApi;
//import ru.kpfu.itis.group400.stashkov.api.generated.dto.JwtResponseDto;
//import ru.kpfu.itis.group400.stashkov.api.generated.dto.LoginRequestDto;
//import ru.kpfu.itis.group400.stashkov.api.generated.dto.RefreshTokenRequestDto;
//import ru.kpfu.itis.group400.stashkov.api.generated.dto.RegisterRequestDto;
//import ru.kpfu.itis.group400.stashkov.api.generated.dto.UserDto;
//import ru.kpfu.itis.group400.stashkov.dto.CreateUserDto;
//import ru.kpfu.itis.group400.stashkov.dto.security.JwtRefreshRequest;
//import ru.kpfu.itis.group400.stashkov.dto.security.JwtRequest;
//import ru.kpfu.itis.group400.stashkov.service.AuthService;
//import ru.kpfu.itis.group400.stashkov.service.UserService;
//import ru.kpfu.itis.group400.stashkov.service.mapper.UserMapper;
//
//@RestController
//@RequiredArgsConstructor
//public class AuthController implements AuthApi {
//
//    private final AuthService authService;
//    private final UserService userService;
//    private final UserMapper userMapper;
//
//    @Override
//    public ResponseEntity<JwtResponseDto> login(@Valid LoginRequestDto loginRequestDto) {
//        JwtRequest request = new JwtRequest(loginRequestDto.getLogin(), loginRequestDto.getPassword());
//        var response = authService.login(request);
//        JwtResponseDto dto = new JwtResponseDto();
//        dto.setAccessToken(response.accessToken());
//        dto.setRefreshToken(response.refreshToken());
//        return ResponseEntity.ok(dto);
//    }
//
//    @Override
//    public ResponseEntity<JwtResponseDto> refreshToken(@Valid RefreshTokenRequestDto refreshTokenRequestDto) {
//        JwtRefreshRequest request = new JwtRefreshRequest(refreshTokenRequestDto.getToken());
//        var response = authService.refresh(request);
//        JwtResponseDto dto = new JwtResponseDto();
//        dto.setAccessToken(response.accessToken());
//        dto.setRefreshToken(response.refreshToken());
//        return ResponseEntity.ok(dto);
//    }
//
//    @Override
//    public ResponseEntity<UserDto> register(@Valid RegisterRequestDto registerRequestDto) {
//        CreateUserDto createUserDto = new CreateUserDto(
//                registerRequestDto.getEmail(),
//                registerRequestDto.getPassword(),
//                registerRequestDto.getName()
//        );
//        userService.createUser(createUserDto);
//        var user = userService.findByEmail(registerRequestDto.getEmail());
//        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toDto(user));
//    }
//}