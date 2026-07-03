package com.poemaster.dto.search;

import com.poemaster.dto.user.UserResponse;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.Poetry;
import lombok.Data;
import java.util.List;

@Data
public class SearchResult {

    private List<Poetry> poetryList;
    private List<UserResponse> userList;
    private List<Post> postList;
}
