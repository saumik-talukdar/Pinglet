package com.pinglet.pingletApi.user.api;

import java.util.UUID;

public interface UserPolicyLookup {

    UserPolicyView getPolicy(UUID userId);
}
