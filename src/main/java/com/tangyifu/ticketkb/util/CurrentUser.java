package com.tangyifu.ticketkb.util;

import java.util.List;

public record CurrentUser(Long id, String username, List<String> roles) {
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    public boolean isHandler() {
        return hasRole("HANDLER") || isAdmin();
    }
}
