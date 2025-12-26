package com.rh.auth_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {
    
    private Long id;
    
    private String username;
    
    private String email;
    
    private String firstName;
    
    private String lastName;
    
    private Long employeeId;
    
    private List<String> roles;
    
    private Boolean enabled;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime lastLogin;
}
