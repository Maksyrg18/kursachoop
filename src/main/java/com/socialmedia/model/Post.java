package com.socialmedia.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

public class Post implements Serializable, Comparable<Post>, Reportable, Searchable, Likeable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private UUID authorId;
    private String content;
    private LocalDateTime createdAt;
    private Set<UUID> likes;
    private List<Comment> comments;
    private int viewCount;

    public Post(UUID authorId, String content) {
        this.id = UUID.randomUUID();
        this.authorId = authorId;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.likes = new HashSet<>();
        this.comments = new ArrayList<>();
        this.viewCount = 0;
    }

    /**
     * Математический метод: Расчет Показателя вовлеченности
     * Формула: (лайки + комментарии) / просмотры * 100%
     * Показатель вовлеченности аудитории в процентах
     */
    public double calculateEngagementRate() {
        if (viewCount == 0) return 0.0;
        return ((double)(getLikesCount() + getCommentsCount()) / viewCount) * 100;
    }

    /**
     * Метод прогнозирования роста вовлеченности
     * Использует линейную экстраполяцию
     */
    public double predictEngagement(int daysAhead) {
        double currentER = calculateEngagementRate();
        double dailyGrowth = 0.5;
        return currentER + (dailyGrowth * daysAhead);
    }

    @Override
    public String generateReport() {
        return String.format("Пост ID: %s\nАвтор: %s\nЛайков: %d\nКомментариев: %d\nПросмотров: %d",
                id, authorId, getLikesCount(), getCommentsCount(), viewCount);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("likes", getLikesCount());
        stats.put("comments", getCommentsCount());
        stats.put("views", viewCount);
        stats.put("contentLength", content.length());
        return stats;
    }

    // Реализация Searchable
    @Override
    public boolean matchesSearch(String query) {
        return content.toLowerCase().contains(query.toLowerCase());
    }

    @Override
    public String getSearchableContent() {
        return content;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Post post = (Post) o;
        return id.equals(post.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Post{" +
                "content='" + content.substring(0, Math.min(50, content.length())) + "..." +
                ", likes=" + likes.size() +
                ", comments=" + comments.size() +
                '}';
    }

    @Override
    public int compareTo(Post other) {
        return Integer.compare(other.getLikesCount(), this.getLikesCount());
    }


    public UUID getId() { return id; }
    public UUID getAuthorId() { return authorId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Set<UUID> getLikes() { return likes; }
    public List<Comment> getComments() { return comments; }
    public int getViewCount() { return viewCount; }
    public void incrementViewCount() { viewCount++; }

    public int getLikesCount() {
        return likes.size();
    }

    public int getCommentsCount() {
        return comments.size();
    }

    public void addLike(UUID userId) {
        likes.add(userId);
    }

    public void removeLike(UUID userId) {
        likes.remove(userId);
    }

    public void addComment(Comment comment) {
        comments.add(comment);
    }

    public boolean hasLiked(UUID userId) {
        return likes.contains(userId);
    }

}