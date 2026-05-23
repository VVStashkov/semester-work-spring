package ru.kpfu.itis.group400.stashkov.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.UserDto;
import ru.kpfu.itis.group400.stashkov.config.properties.MailProperties;
import ru.kpfu.itis.group400.stashkov.dto.CreateUserDto;
import ru.kpfu.itis.group400.stashkov.entity.Role;
import ru.kpfu.itis.group400.stashkov.entity.User;
import ru.kpfu.itis.group400.stashkov.exception.UserNotFoundException;
import ru.kpfu.itis.group400.stashkov.repository.UserRepository;
import ru.kpfu.itis.group400.stashkov.service.mapper.UserMapper;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailProperties mailProperties;
    private final JavaMailSender mailSender;
    private final UserMapper userMapper;

    public List<UserDto> getAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "users", key = "#email")
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(email));
    }

    @Transactional
    public void createUser(CreateUserDto createUserDto) {
        if (userRepository.existsByEmail(createUserDto.email())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();
        user.setEmail(createUserDto.email());
        user.setPassword(passwordEncoder.encode(createUserDto.password()));
        user.setName(createUserDto.name());
        user.setEnabled(false);
        user.setVerificationCode(UUID.randomUUID().toString());
        user.setRole(Role.USER);

        userRepository.save(user);
        sendVerificationMail(createUserDto, user.getVerificationCode());
    }

    @CacheEvict(value = "users", allEntries = true)
    @Transactional
    public void updateUserName(String email, String newName) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + email));
        user.setName(newName);
        userRepository.save(user);
    }

    @CacheEvict(value = "users", allEntries = true)
    @Transactional
    public boolean verifyUser(String code) {
        Optional<User> userOpt = userRepository.findByVerificationCode(code);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setEnabled(true);
            user.setVerificationCode(null);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    private void sendVerificationMail(CreateUserDto createUserDto, String verificationCode) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(mailProperties.from(), mailProperties.sender());
            helper.setTo(createUserDto.email());
            helper.setSubject(mailProperties.subject());

            String content = mailProperties.content()
                    .replace("$name", createUserDto.name())
                    .replace("$url", mailProperties.baseUrl() + "/verification?code=" + verificationCode);
            helper.setText(content, true);

            mailSender.send(mimeMessage);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException("Failed to send verification email", e);
        }
    }
}