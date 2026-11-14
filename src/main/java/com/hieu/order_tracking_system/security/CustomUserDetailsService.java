package com.hieu.order_tracking_system.security;

import com.hieu.order_tracking_system.entity.User;
import com.hieu.order_tracking_system.respository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepo userRepo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<User> userOptional = userRepo.findByEmail(email);

        if (!userOptional.isPresent()) {
            throw new UsernameNotFoundException("Email người dùng không hợp lệ");
        }
        User user = userOptional.get();
        return new CustomUserDetails(user);
    }
}
