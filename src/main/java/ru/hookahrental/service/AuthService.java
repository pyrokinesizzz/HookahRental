package ru.hookahrental.service;

import ru.hookahrental.domain.Customer;
import ru.hookahrental.domain.User;
import ru.hookahrental.repository.UserRepository;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

public class AuthService {

    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private final UserRepository userRepository;
    private final CustomerService customerService;

    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            CustomerService customerService
    ) {
        if (userRepository == null || customerService == null) {
            throw new IllegalArgumentException(
                    "Сервисы и репозитории не могут быть null"
            );
        }

        this.userRepository = userRepository;
        this.customerService = customerService;
    }

    public User register(
            String username,
            String password,
            String name,
            String phone
    ) {
        username = username == null ? "" : username.trim();

        if (username.isBlank()) {
            throw new IllegalArgumentException("Введите логин");
        }

        if (username.length() > 50) {
            throw new IllegalArgumentException(
                    "Логин не должен превышать 50 символов"
            );
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Пароль должен содержать минимум 8 символов"
            );
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException(
                    "Пользователь с таким логином уже существует"
            );
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Введите имя");
        }

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Введите телефон");
        }

        Customer customer = customerService.createCustomer(
                name.trim(),
                phone.trim()
        );

        String passwordHash = hashPassword(password);

        User user = new User(
                UUID.randomUUID(),
                username,
                passwordHash,
                "USER",
                customer.getId()
        );

        return userRepository.save(user);
    }

    public Optional<User> authenticate(
            String username,
            String password
    ) {
        if (username == null || password == null) {
            return Optional.empty();
        }

        Optional<User> userOptional =
                userRepository.findByUsername(username.trim());

        if (userOptional.isEmpty()) {
            return Optional.empty();
        }

        User user = userOptional.get();

        if (verifyPassword(password, user.getPasswordHash())) {
            return Optional.of(user);
        }

        return Optional.empty();
    }

    private String hashPassword(String password) {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);

        byte[] hash = generateHash(password, salt);

        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    private boolean verifyPassword(
            String password,
            String storedHash
    ) {
        try {
            String[] parts = storedHash.split(":");

            if (parts.length != 2) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

            byte[] actualHash = generateHash(password, salt);

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] generateHash(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {
            throw new RuntimeException(
                    "Ошибка при хешировании пароля", e
            );

        } finally {
            spec.clearPassword();
        }
    }
}
