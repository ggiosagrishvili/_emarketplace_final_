package org.example.emarketplace.service;

import org.example.emarketplace.model.User;
import org.example.emarketplace.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void registerUser(String username, String email, String password, String birthdayStr) {
        if (username == null || username.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Username and Email cannot be empty!");
        }

        if (userRepository.findByUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("Username already exists!");
        }

        if (userRepository.findByEmail(email.trim()).isPresent()) {
            throw new IllegalArgumentException("Email already exists!");
        }

        LocalDate birthday;
        try {
            String cleanDate = birthdayStr.trim().replaceAll("//+", "/");
            if (cleanDate.contains("/")) {
                String[] parts = cleanDate.split("/");
                if (parts[0].length() == 4) {
                    birthday = LocalDate.parse(cleanDate, DateTimeFormatter.ofPattern("yyyy/MM/dd"));
                } else {
                    birthday = LocalDate.parse(cleanDate, DateTimeFormatter.ofPattern("MM/dd/yyyy"));
                }
            } else {
                birthday = LocalDate.parse(cleanDate);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Please use correct date format (YYYY-MM-DD or MM/DD/YYYY)!");
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = new User(username.trim(), email.trim(), hashedPassword, birthday);
        userRepository.save(user);
    }

    public User login(String identifier, String password) {
        Optional<User> userOpt = userRepository.findByUsername(identifier.trim());
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(identifier.trim());
        }

        if (userOpt.isPresent() && BCrypt.checkpw(password, userOpt.get().getPassword())) {
            return userOpt.get();
        }

        throw new IllegalArgumentException("Invalid username/email or password!");
    }
}