package org.slr.TrainParcelAdvisorSL.service;

import org.slr.TrainParcelAdvisorSL.entities.User;

public interface OAuthService {
    User getUserByUsername(String username);
}
