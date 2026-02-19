package org.slrparcelwebbe.service;

import org.slrparcelwebbe.entities.User;
import org.slrparcelwebbe.models.request.Login.UserLoginCredentialsRequest;
import org.slrparcelwebbe.models.request.SignUp.SignUpRequest;
import org.slrparcelwebbe.models.response.DefaultResponse;
import org.slrparcelwebbe.models.response.admin.DashboardStatsResponse;
import org.slrparcelwebbe.models.response.admin.UserListResponse;
import org.slrparcelwebbe.models.request.admin.ChangeUserStatusRequest;
import java.util.List;

public interface UserService {
    DefaultResponse login(UserLoginCredentialsRequest userLoginCredentialsRequest);
    DefaultResponse signUp(SignUpRequest signUpRequest);
    User getUserByUsername(String username);

    /**
     * Get dashboard statistics for admin
     * @return Dashboard statistics
     */
    DashboardStatsResponse getDashboardStats();

    /**
     * Get list of all users for admin dashboard
     * @return List of user details
     */
    List<UserListResponse> getUserList();

    /**
     * Change the status of a user
     * @param request The request containing user ID and new status
     * @return DefaultResponse indicating success or failure
     */
    DefaultResponse changeUserStatus(ChangeUserStatusRequest request);
}
