package com.priceguard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO returned after successful authentication.
 *
 * Contains the JWT token the client must include in the
 * Authorization header for all subsequent requests:
 *     Authorization: Bearer <token>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private Long userId;
    private String token;
    private String type = "Bearer";
    private String email;
    private String name;
}
