package com.codehck.BooksWave.DTO;

import com.codehck.BooksWave.Entities.User;
import com.codehck.BooksWave.Entities.UserLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UserDTO(
        Integer id,
        @NotNull Integer userLevel,
        @NotBlank String username,
        LocalDateTime bannedUntil,
        LocalDateTime suspendedAt,
        LocalDateTime lastLogin,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Integer createdBy,
        Integer updatedBy
        ) {
    public static UserDTO toDTO(User user){
        return new UserDTO(user.getId(),
                user.getUserLevel().getId(),
                user.getUsername(),
                user.getBannedUntil(),
                user.getSuspendedAt(),
                user.getLastLogin(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                (user.getCreatedByID()!=null)?user.getCreatedByID():null,
                (user.getUpdatedByID()!=null)?user.getUpdatedByID():null);
    }
}
