package com.rs.Learnin_Management_System.service;


import com.rs.Learnin_Management_System.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User saveUser(User user);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> getAllInstructors();


}
