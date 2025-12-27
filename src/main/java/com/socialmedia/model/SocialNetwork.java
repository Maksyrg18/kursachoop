package com.socialmedia.model;
import java.util.stream.Stream;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDate;  // <-- ДОБАВИТЬ

public class SocialNetwork implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DATA_FILE = "social_network_data.ser";

    private Map<UUID, User> users;
    private Map<UUID, Post> posts;
    private Map<UUID, Comment> comments;
    private UUID currentUserId;

    private static SocialNetwork instance;

    private SocialNetwork() {
        this.users = new HashMap<>();
        this.posts = new HashMap<>();
        this.comments = new HashMap<>();
    }

    public static SocialNetwork getInstance() {
        if (instance == null) {
            instance = loadFromFile();
            if (instance == null) {
                instance = new SocialNetwork();
            }
        }
        return instance;
    }


    /**
     * Математический метод: Расчет среднего Engagement Rate по сети
     * Использует Stream API для агрегации
     */
    public double calculateAverageEngagementRate() {
        if (posts.isEmpty()) return 0.0;

        double totalER = posts.values().stream()
                .mapToDouble(Post::calculateEngagementRate)
                .sum();

        return totalER / posts.size();
    }

    /**
     * Метод линейной регрессии для прогнозирования активности
     * Прогнозирует количество постов на следующий день
     */
    public int predictPostsForNextDay() {
        // Упрощенная линейная регрессия y = a + bx
        List<Post> allPosts = new ArrayList<>(posts.values());
        if (allPosts.size() < 2) return 0;

        // Группируем посты по дням
        Map<LocalDate, Long> postsByDay = allPosts.stream()
                .collect(Collectors.groupingBy(
                        post -> post.getCreatedAt().toLocalDate(),
                        Collectors.counting()
                ));

        if (postsByDay.size() < 2) return 0;

        List<LocalDate> dates = new ArrayList<>(postsByDay.keySet());
        dates.sort(LocalDate::compareTo);

        // Линейная регрессия
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        int n = dates.size();

        for (int i = 0; i < n; i++) {
            double x = i; // день как число
            double y = postsByDay.get(dates.get(i));
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        // Вычисляем коэффициенты
        double b = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double a = (sumY - b * sumX) / n;

        // Прогноз на следующий день
        return (int) Math.max(2, a + b * n);
    }

    public User registerUser(String username, String email, String password) {
        User user = new User(username, email, password);
        users.put(user.getId(), user);
        saveToFile();
        return user;
    }



    public List<Post> getFollowingPosts(UUID userId) {
        User user = users.get(userId);
        if (user == null) return new ArrayList<>();

        return user.getFollowing().stream()
                .flatMap(followingId -> {
                    User followingUser = users.get(followingId);
                    return followingUser != null ?
                            followingUser.getPosts().stream().map(postId -> posts.get(postId)) :
                            Stream.empty();
                })
                .filter(post -> post != null)
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .collect(Collectors.toList());
    }

    public User login(String email, String password) {
        return users.values().stream()
                .filter(user -> user.getEmail().equals(email) && user.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }


    public Post createPost(UUID authorId, String content) {
        User author = users.get(authorId);
        if (author == null) return null;

        Post post = new Post(authorId, content);
        posts.put(post.getId(), post);
        author.addPost(post.getId());


        notifyFollowersAboutNewPost(author, post);

        saveToFile();
        return post;
    }

    private void notifyFollowersAboutNewPost(User author, Post post) {
        author.getFollowers().forEach(followerId -> {
            User follower = users.get(followerId);
            if (follower != null) {
                Notification notification = new Notification(
                        Notification.Type.NEW_FOLLOWER,
                        author.getUsername() + " создал новый пост",
                        author.getId(),
                        post.getId()
                );
                follower.addNotification(notification);
            }
        });
    }


    public Comment createComment(UUID postId, UUID authorId, String content) {
        Post post = posts.get(postId);
        if (post == null) return null;

        Comment comment = new Comment(postId, authorId, content);
        comments.put(comment.getId(), comment);
        post.addComment(comment);


        User postAuthor = users.get(post.getAuthorId());
        if (postAuthor != null && !postAuthor.getId().equals(authorId)) {
            User commentAuthor = users.get(authorId);
            Notification notification = new Notification(
                    Notification.Type.NEW_COMMENT,
                    commentAuthor.getUsername() + " прокомментировал ваш пост",
                    authorId,
                    postId
            );
            postAuthor.addNotification(notification);
        }

        saveToFile();
        return comment;
    }


    public void likePost(UUID postId, UUID userId) {
        Post post = posts.get(postId);
        if (post != null && !post.hasLiked(userId)) {
            post.addLike(userId);


            User postAuthor = users.get(post.getAuthorId());
            if (postAuthor != null && !postAuthor.getId().equals(userId)) {
                User liker = users.get(userId);
                Notification notification = new Notification(
                        Notification.Type.POST_LIKE,
                        liker.getUsername() + " поставил лайк вашему посту",
                        userId,
                        postId
                );
                postAuthor.addNotification(notification);
            }

            saveToFile();
        }
    }

    public void unfollowUser(UUID followerId, UUID followingId) {
        User follower = users.get(followerId);
        User following = users.get(followingId);

        if (follower != null && following != null) {
            follower.removeFollowing(followingId);
            following.removeFollower(followerId);
            saveToFile();
        }
    }

    public void followUser(UUID followerId, UUID followingId) {
        User follower = users.get(followerId);
        User following = users.get(followingId);

        if (follower != null && following != null && !follower.getId().equals(followingId)) {

            if (!follower.getFollowing().contains(followingId)) {
                follower.addFollowing(followingId);
                following.addFollower(followerId);


                Notification notification = new Notification(
                        Notification.Type.NEW_FOLLOWER,
                        follower.getUsername() + " подписался на вас",
                        followerId,
                        followingId
                );
                following.addNotification(notification);

                saveToFile();
            }
        }
    }


    public Post getMostLikedPost() {
        return posts.values().stream()
                .max(Comparator.comparingInt(Post::getLikesCount))
                .orElse(null);
    }

    public Post getMostCommentedPost() {
        return posts.values().stream()
                .max(Comparator.comparingInt(Post::getCommentsCount))
                .orElse(null);
    }

    public User getUserWithMostFollowers() {
        return users.values().stream()
                .max(Comparator.comparingInt(user -> user.getFollowers().size()))
                .orElse(null);
    }

    public List<Post> getTrendingPosts(int limit) {
        return posts.values().stream()
                .sorted(Comparator.comparingInt(Post::getLikesCount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<User> getSuggestedUsers(UUID currentUserId, int limit) {
        User currentUser = users.get(currentUserId);
        if (currentUser == null) return new ArrayList<>();

        return users.values().stream()
                .filter(user -> !user.getId().equals(currentUserId))
                .filter(user -> !currentUser.getFollowing().contains(user.getId()))
                .sorted((u1, u2) -> Integer.compare(u2.getFollowers().size(), u1.getFollowers().size()))
                .limit(limit)
                .collect(Collectors.toList());
    }


    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(this);
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    private static SocialNetwork loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return null;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (SocialNetwork) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data: " + e.getMessage());
            return null;
        }
    }


    public Map<UUID, User> getUsers() { return users; }
    public Map<UUID, Post> getPosts() { return posts; }
    public Map<UUID, Comment> getComments() { return comments; }
    public UUID getCurrentUserId() { return currentUserId; }
    public void setCurrentUserId(UUID currentUserId) { this.currentUserId = currentUserId; }
    public User getCurrentUser() { return users.get(currentUserId); }
}