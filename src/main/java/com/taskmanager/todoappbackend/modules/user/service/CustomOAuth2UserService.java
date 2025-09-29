package com.taskmanager.todoappbackend.modules.user.service;

import com.taskmanager.todoappbackend.modules.user.model.User;
import com.taskmanager.todoappbackend.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);

        String email = oauth2User.getAttribute("email");
        Optional<User> userOptional = userRepository.findByEmail(email);

        User user;
        if (userOptional.isPresent()) {
            user = userOptional.get();
            // Update existing user's details
            user.setName(oauth2User.getAttribute("name"));
            user.setGivenName(oauth2User.getAttribute("given_name"));
            user.setFamilyName(oauth2User.getAttribute("family_name"));
            user.setPictureUrl(oauth2User.getAttribute("picture"));
        } else {
            // Create a new user
            user = new User();
            user.setId(oauth2User.getAttribute("sub"));
            user.setEmail(email);
            user.setName(oauth2User.getAttribute("name"));
            user.setGivenName(oauth2User.getAttribute("given_name"));
            user.setFamilyName(oauth2User.getAttribute("family_name"));
            user.setPictureUrl(oauth2User.getAttribute("picture"));
        }

        userRepository.save(user);

        return oauth2User;
    }
}
