package org.slr.TrainParcelAdvisorSL.service;

import org.slr.TrainParcelAdvisorSL.entities.User;
import org.slr.TrainParcelAdvisorSL.models.request.login.UserLoginCredentialsRequest;
import org.slr.TrainParcelAdvisorSL.models.request.signup.SignUpRequest;
import org.slr.TrainParcelAdvisorSL.models.request.admin.ChangeUserStatusRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.models.response.admin.DashboardStatsResponse;
import org.slr.TrainParcelAdvisorSL.models.response.admin.UserListResponse;

import java.util.List;

public interface UserService {
    DefaultResponse login(UserLoginCredentialsRequest userLoginCredentialsRequest);
    DefaultResponse signUp(SignUpRequest signUpRequest);
    User getUserByUsername(String username);
    DashboardStatsResponse getDashboardStats();
    List<UserListResponse> getUserList();
    DefaultResponse changeUserStatus(ChangeUserStatusRequest request);
}
