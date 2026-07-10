package com.example.petpulse.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.petpulse.entity.SystemUser;
import com.example.petpulse.entity.User;
import com.example.petpulse.repository.SystemUserRepo;
import com.example.petpulse.repository.UserRepository;

import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private SystemUserRepo systemUserRepo;

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Try to load regular User from UserRepository by username
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            return UserDetailsImpl.build(userOpt.get());
        }

        // 2. Fall back to loading SystemUser from SystemUserRepo by email
        Optional<SystemUser> systemUserOpt = systemUserRepo.findByEmail(username);
        if (systemUserOpt.isPresent()) {
            return UserDetailsImpl.build(systemUserOpt.get());
        }

        throw new UsernameNotFoundException("User Not Found with username or email: " + username);
    }
}