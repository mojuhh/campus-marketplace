package com.campusmarketplace.bl.repository;

import com.campusmarketplace.bl.model.User;
import com.campusmarketplace.bl.model.VerificationToken;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(int userId);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    void delete(int userId);
    void saveToken(VerificationToken token);
    Optional<VerificationToken> findToken(String token);
}
