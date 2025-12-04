package com.inno.authentication.service.impl;

import com.inno.authentication.dto.UpdateCurrentUserDto;
import com.inno.authentication.dto.RefreshPasswordDto;
import com.inno.authentication.dto.RegisterRequestDto;
import com.inno.authentication.exception.EmailAlreadyUseException;
import com.inno.authentication.exception.InvalidOldPasswordException;
import com.inno.authentication.exception.PasswordNotMatchException;
import com.inno.authentication.exception.RoleNotFoundException;
import com.inno.authentication.exception.UnauthorizedPasswordChangeException;
import com.inno.authentication.exception.UserNotFoundException;
import com.inno.authentication.model.CurrentUser;
import com.inno.authentication.model.Role;
import com.inno.authentication.repositiry.CurrentUserRepository;
import com.inno.authentication.repositiry.RoleRepository;
import com.inno.authentication.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final CurrentUserRepository currentUserRepository;

    private final PasswordEncoder passwordEncoder;

    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void registerUser(RegisterRequestDto registerRequestDto) {
        if(!registerRequestDto.password().equals(registerRequestDto.repeatPassword()))
            throw new PasswordNotMatchException();
        if (currentUserRepository.findByEmail(registerRequestDto.email()).isPresent())
            throw new EmailAlreadyUseException(registerRequestDto.email());
        CurrentUser user = CurrentUser.builder()
                .email(registerRequestDto.email())
                .password(passwordEncoder.encode(registerRequestDto.password()))
                .roles(getRoles(registerRequestDto.roles()))
                .isBlocked(false)
                .build();
        currentUserRepository.save(user);
    }

    @Override
    @Transactional
    public void updateCurrentUser(UpdateCurrentUserDto updateCurrentUserDto) throws UserNotFoundException {
        CurrentUser user = currentUserRepository.findByEmail(updateCurrentUserDto.email())
                .orElseThrow(() -> new UserNotFoundException(updateCurrentUserDto.email()));
        if(updateCurrentUserDto.isBlocked() != null)
            user.setIsBlocked(!updateCurrentUserDto.isBlocked());
        if(updateCurrentUserDto.roles() != null)
            user.setRoles(getRoles(updateCurrentUserDto.roles()));
        currentUserRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return currentUserRepository.findByEmailWithRoles(email)
                .map(currentUser ->
                        User.builder()
                                .username(currentUser.getEmail())
                                .password(currentUser.getPassword())
                                .roles(getRoles(currentUser))
                                .disabled(currentUser.getIsBlocked())
                                .build())
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    @Transactional
    public void refreshPassword(final String email, final RefreshPasswordDto refreshPasswordDto) {
        if (!refreshPasswordDto.newPassword().equals(refreshPasswordDto.repeatPassword())) {
            throw new PasswordNotMatchException();
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = authentication.getName();

        CurrentUser user = currentUserRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(String.valueOf(email)));

        if (!user.getEmail().equals(currentUserEmail)) {
            throw new UnauthorizedPasswordChangeException();
        }

        if (!passwordEncoder.matches(refreshPasswordDto.oldPassword(), user.getPassword())) {
            throw new InvalidOldPasswordException();
        }

        user.setPassword(passwordEncoder.encode(refreshPasswordDto.newPassword()));
        currentUserRepository.save(user);
    }

    private String[] getRoles(CurrentUser currentUser) {
        return currentUser.getRoles().stream()
                .map(Role::getRole)
                .toArray(String[]::new);
    }


    private List<Role> getRoles(List<String> roles) throws RoleNotFoundException {
        List<Role> roleList = new ArrayList<>();
        for (String role : roles) {
            roleList.add(roleRepository.findByRole(role)
                    .orElseThrow(() -> new RoleNotFoundException(role)));
        }
        return roleList;
    }
}
