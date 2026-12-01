package com.odan.application.users.findusers;

import com.odan.application.users.findusers.FindUsersResponse.FindUsersItem;
import java.util.ArrayList;
import java.util.List;

public final class FindUsersMapper
{

    public FindUsersResponse toResponse(List<FindUsersRow> rows)
    {
        var items = new ArrayList<FindUsersItem>();
        for (var row : rows) {
            var item = new FindUsersItem();
            item.id = row.id;
            item.username = row.username;
            item.email = row.email;
            item.firstName = row.firstName;
            item.lastName = row.lastName;
            items.add(item);
        }

        var response = new FindUsersResponse();
        response.users = items;

        return response;
    }
}
