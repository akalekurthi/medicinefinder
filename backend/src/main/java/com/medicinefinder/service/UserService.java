package com.medicinefinder.service;

import com.medicinefinder.model.User;
import com.medicinefinder.model.UserRole;
import com.medicinefinder.repository.UserRepository;
import com.medicinefinder.dto.UserRegistrationDto;
import com.medicinefinder.dto.UserLoginDto;
import com.medicinefinder.dto.UserUpdateDto;
import com.medicinefinder.exception.ResourceNotFoundException;
import com.medicinefinder.exception.UserAlreadyExistsException;
import com.medicinefinder.exception.InvalidCredentialsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(UserRegistrationDto registrationDto) {
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new UserAlreadyExistsException("User with email " + registrationDto.getEmail() + " already exists");
        }

        User user = new User();
        user.setName(registrationDto.getName());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setPhone(registrationDto.getPhone());
        user.setLatitude(registrationDto.getLatitude());
        user.setLongitude(registrationDto.getLongitude());
        user.setAddress(registrationDto.getAddress());
        user.setRole(UserRole.USER);
        user.setActive(true);

        return userRepository.save(user);
    }

    public User registerPharmacy(UserRegistrationDto registrationDto) {
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new UserAlreadyExistsException("Pharmacy with email " + registrationDto.getEmail() + " already exists");
        }

        User pharmacy = new User();
        pharmacy.setName(registrationDto.getName());
        pharmacy.setEmail(registrationDto.getEmail());
        pharmacy.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        pharmacy.setPhone(registrationDto.getPhone());
        pharmacy.setLatitude(registrationDto.getLatitude());
        pharmacy.setLongitude(registrationDto.getLongitude());
        pharmacy.setAddress(registrationDto.getAddress());
        pharmacy.setRole(UserRole.PHARMACY);
        pharmacy.setActive(true);

        return userRepository.save(pharmacy);
    }

    public User authenticateUser(UserLoginDto loginDto) {
        Optional<User> userOpt = userRepository.findByEmail(loginDto.getEmail());
        
        if (userOpt.isEmpty() || !passwordEncoder.matches(loginDto.getPassword(), userOpt.get().getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            throw new InvalidCredentialsException("Account is deactivated");
        }

        return user;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    public List<User> getAllPharmacies() {
        return userRepository.findAllActivePharmacies();
    }

    public List<User> getNearbyPharmacies(Double latitude, Double longitude, Double radiusKm) {
        return userRepository.findNearbyPharmacies(latitude, longitude, radiusKm);
    }

    public List<User> searchPharmaciesByName(String name) {
        return userRepository.findPharmaciesByNameContaining(name);
    }

    public User updateUser(Long userId, UserUpdateDto updateDto) {
        User user = getUserById(userId);
        
        if (updateDto.getName() != null) {
            user.setName(updateDto.getName());
        }
        if (updateDto.getPhone() != null) {
            user.setPhone(updateDto.getPhone());
        }
        if (updateDto.getLatitude() != null) {
            user.setLatitude(updateDto.getLatitude());
        }
        if (updateDto.getLongitude() != null) {
            user.setLongitude(updateDto.getLongitude());
        }
        if (updateDto.getAddress() != null) {
            user.setAddress(updateDto.getAddress());
        }

        return userRepository.save(user);
    }

    public void deactivateUser(Long userId) {
        User user = getUserById(userId);
        user.setActive(false);
        userRepository.save(user);
    }

    public void activateUser(Long userId) {
        User user = getUserById(userId);
        user.setActive(true);
        userRepository.save(user);
    }

    public boolean isEmailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public long getPharmacyCount() {
        return userRepository.countByRole(UserRole.PHARMACY);
    }

    public long getUserCount() {
        return userRepository.countByRole(UserRole.USER);
    }
} 