package org.slrparcelwebbe.models.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserListResponse {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private String nic;
    private String mobileNumber;
    private String station;
    private String role;
    private String status;
    private LocalDateTime createdDateTime;
    private LocalDateTime lastModifiedDateTime;
} 