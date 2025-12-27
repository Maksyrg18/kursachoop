package com.socialmedia.model;

import java.util.UUID;

public interface Likeable {
    void addLike(UUID userId);
    void removeLike(UUID userId);  // <-- ДОЛЖЕН БЫТЬ UUID параметр
    int getLikesCount();
    boolean hasLiked(UUID userId);
}
