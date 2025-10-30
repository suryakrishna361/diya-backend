package com.diya.backend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    private String name;
    private String email;
    private String phone;
    private String password;
    private String role; // WHOLESALER / RETAILER
}
