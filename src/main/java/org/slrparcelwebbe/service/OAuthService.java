package org.slrparcelwebbe.service;

import org.slrparcelwebbe.entities.User;

public interface OAuthService {
    User getUserByUsername(String username);
}
