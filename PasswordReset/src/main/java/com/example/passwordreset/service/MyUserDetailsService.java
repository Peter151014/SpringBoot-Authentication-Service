package com.example.passwordreset.service;

import com.example.passwordreset.Repository.UserRepo;
import com.example.passwordreset.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {

    private UserRepo userRepo;

    public MyUserDetailsService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user =  userRepo.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException(email);
        }

        return new MyUserDetails(user);
    }
}
