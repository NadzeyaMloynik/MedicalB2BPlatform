package com.inno.userservice.testutil;

import com.inno.userservice.dto.createdtos.UserCreateDto;
import com.inno.userservice.dto.outdtos.UserDto;
import com.inno.userservice.dto.updatedtos.UserUpdateDto;
import com.inno.userservice.enums.UserRole;
import com.inno.userservice.model.Company;
import com.inno.userservice.model.User;

import java.time.LocalDate;

public class UserFactory {

    public static User createUser(Long id, String name, String surname, String email, LocalDate date) {
        return User.builder()
                .id(id)
                .name(name)
                .surname(surname)
                .email(email)
                .birthDate(date)
                .availability(true)
                .role(UserRole.OPERATOR)
                .build();
    }

    public static User createUserWithCompany(Long id, String name, String surname, String email, 
                                            LocalDate date, Company company, UserRole role) {
        return User.builder()
                .id(id)
                .name(name)
                .surname(surname)
                .email(email)
                .birthDate(date)
                .availability(true)
                .role(role)
                .company(company)
                .build();
    }

    public static UserDto createUserDto(User user) {
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getBirthDate(),
                user.getEmail(),
                user.getAvailability(),
                user.getRole()
        );
    }

    public static UserCreateDto createUserCreateDto(User user, Long companyId, UserRole role) {
        return UserCreateDto.builder()
                .name(user.getName())
                .surname(user.getSurname())
                .birthDate(user.getBirthDate())
                .email(user.getEmail())
                .companyId(companyId)
                .role(role)
                .build();
    }

    public static UserUpdateDto createUserUpdateDto(String name, String surname, String email, LocalDate date) {
        return new UserUpdateDto(name, surname, date, email);
    }
}
