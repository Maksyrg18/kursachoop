package com.socialmedia.model;

import java.io.Serializable;
import java.util.*;

public class User implements Serializable, Reportable, Searchable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private String username;
    private String email;
    private String password;
    private Set<UUID> followers;
    private Set<UUID> following;
    private List<UUID> posts;
    private transient List<Notification> notifications;

    public User(String username, String email, String password) {
        this.id = UUID.randomUUID();
        this.username = username;
        this.email = email;
        this.password = password;
        this.followers = new HashSet<>();
        this.following = new HashSet<>();
        this.posts = new ArrayList<>();
        this.notifications = new ArrayList<>();
    }

    @Override
    public String generateReport() {
        return String.format("Пользователь: %s\nEmail: %s\nПодписчиков: %d\nПодписок: %d\nПостов: %d",
                username, email, followers.size(), following.size(), posts.size());
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("followers", followers.size());
        stats.put("following", following.size());
        stats.put("posts", posts.size());
        return stats;
    }

    @Override
    public boolean matchesSearch(String query) {
        return username.toLowerCase().contains(query.toLowerCase()) ||
                email.toLowerCase().contains(query.toLowerCase());
    }

    @Override
    public String getSearchableContent() {
        return username + " " + email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id.equals(user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", followers=" + followers.size() +
                '}';
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Set<UUID> getFollowers() { return followers; }
    public Set<UUID> getFollowing() { return following; }
    public List<UUID> getPosts() { return posts; }
    public List<Notification> getNotifications() { return notifications; }

    public void addFollower(UUID userId) {
        followers.add(userId);
    }

    public void removeFollower(UUID userId) {
        followers.remove(userId);
    }

    public void addFollowing(UUID userId) {
        following.add(userId);
    }

    public void removeFollowing(UUID userId) {
        following.remove(userId);
    }

    public void addPost(UUID postId) {
        posts.add(postId);
    }

    public void addNotification(Notification notification) {
        if (notifications == null) {
            notifications = new ArrayList<>();
        }
        notifications.add(notification);
    }

}