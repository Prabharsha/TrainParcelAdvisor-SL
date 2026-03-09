package org.slr.TrainParcelAdvisorSL.models.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserListResponse {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String nic;
    private String mobileNumber;
    private String role;
    private String status;
    private String station;
    private LocalDateTime createdDateTime;
    private LocalDateTime updatedDateTime;
}
