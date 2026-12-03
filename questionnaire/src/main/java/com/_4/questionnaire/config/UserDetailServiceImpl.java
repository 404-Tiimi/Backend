package com._4.questionnaire.config;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com._4.questionnaire.domain.User;
import com._4.questionnaire.domain.UserRepository;

// A service that Spring Security uses to retrieve the user's login credentials.
@Service 
public class UserDetailServiceImpl implements UserDetailsService {

    // A repository used for searching the user database.
    private final UserRepository repository;

    // Spring passes the repository to the service.
    public UserDetailServiceImpl(UserRepository repository){
        this.repository = repository;
    }

    // Searches for a user based on their username.
    @Override 
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
        // If the user cannot be found, the login process will be interrupted due to an error.
        User curuser = repository.findByUsername(username)
        .orElseThrow(()-> new UsernameNotFoundException("User not found: " + username));
       
        // Creates the user data used by Spring Security.
        return new org.springframework.security.core.userdetails.User(
            curuser.getUsername(),
            curuser.getHashPassword(),
            AuthorityUtils.createAuthorityList(curuser.getRole()));
    }
}
