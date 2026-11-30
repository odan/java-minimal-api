package com.odan.application.users.findusers;

import java.util.List;

public record FindUsersResponse(List<FindUsersItem> users) {
    public record FindUsersItem(long id, String username, String email) {
    }
}
