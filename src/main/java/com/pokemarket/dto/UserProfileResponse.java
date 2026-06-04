package com.pokemarket.dto;

import com.pokemarket.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileResponse {
    private Long userId;
    private String firstname;
    private String lastname;
    private String email;
    private String nickname;
    private Role role;
    private BigDecimal wallet;
}
