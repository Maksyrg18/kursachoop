package com.socialmedia.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

public class Comment implements Serializable, Likeable, Reportable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private UUID postId;
    private UUID authorId;
    private String content;
    private LocalDateTime createdAt;
    private Set<UUID> likes;

    public Comment(UUID postId, UUID authorId, String content) {
        this.id = UUID.randomUUID();
        this.postId = postId;
        this.authorId = authorId;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.likes = new HashSet<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Comment comment = (Comment) o;
        return id.equals(comment.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Comment{" +
                "content='" + content + '\'' +
                ", likes=" + likes.size() +
                '}';
    }

    // Реализация интерфейса Likeable
    @Override
    public void addLike(UUID userId) {
        likes.add(userId);
    }

    @Override
    public void removeLike(UUID userId) {
        likes.remove(userId);
    }

    @Override
    public int getLikesCount() {
        return likes.size();
    }

    @Override
    public boolean hasLiked(UUID userId) {
        return likes.contains(userId);
    }

    // Реализация интерфейса Reportable
    @Override
    public String generateReport() {
        return String.format("Комментарий ID: %s\n" +
                        "Автор: %s\n" +
                        "Пост: %s\n" +
                        "Лайков: %d\n" +
                        "Длина: %d символов\n" +
                        "Создан: %s",
                id,
                authorId,
                postId,
                getLikesCount(),
                content.length(),
                createdAt.toLocalDate());
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("id", id.toString());
        stats.put("authorId", authorId.toString());
        stats.put("postId", postId.toString());
        stats.put("likesCount", getLikesCount());
        stats.put("contentLength", content.length());
        stats.put("createdAt", createdAt.toString());
        stats.put("likes", new ArrayList<>(likes));
        return stats;
    }

    // Getters
    public UUID getId() {
        return id;
    }



    public UUID getAuthorId() {
        return authorId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


}