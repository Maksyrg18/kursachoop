package com.socialmedia.controller;

import javafx.scene.control.TextArea;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.util.ArrayList;
import java.util.List;

import java.util.stream.Collectors;
import com.socialmedia.utils.ReportGenerator;
import com.socialmedia.utils.SearchEngine;

import com.socialmedia.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import javafx.stage.FileChooser;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.UUID;


public class MainController {

    @FXML private ListView<Post> postsListView;
    @FXML private TextArea newPostTextArea;
    @FXML private ListView<Notification> notificationsListView;
    @FXML private Label usernameLabel;
    @FXML private Label followersCountLabel;
    @FXML private Label followingCountLabel;
    @FXML private VBox statisticsBox;
    @FXML private ListView<User> suggestedUsersListView;

    private SocialNetwork socialNetwork;

    @FXML
    public void initialize() {
        socialNetwork = SocialNetwork.getInstance();
        loadUserData();
        loadAllPosts();
        loadNotifications();
        loadSuggestedUsers();
        showStatistics();
    }

    @FXML
    private void showMathematicalAnalysis() {
        StringBuilder analysis = new StringBuilder();
        analysis.append("МАТЕМАТИЧЕСКИЙ АНАЛИЗ ДАННЫХ\n");
        analysis.append("================================\n\n");

        // 1. Средний Engagement Rate
        double avgER = socialNetwork.calculateAverageEngagementRate();
        analysis.append(String.format("1. Средний Engagement Rate: %.2f%%\n", avgER));
        analysis.append("   (лайки + комментарии) / просмотры * 100%\n\n");

        // 2. Прогноз постов на завтра
        int predictedPosts = socialNetwork.predictPostsForNextDay();
        analysis.append(String.format("2. Прогноз постов на завтра: %d\n", predictedPosts));
        analysis.append("   Метод: линейная регрессия (y = a + bx)\n\n");

        // 3. Анализ постов по ER
        analysis.append("3. Топ-5 постов по вовлеченности (ER):\n");
        socialNetwork.getPosts().values().stream()
                .sorted((p1, p2) -> Double.compare(
                        p2.calculateEngagementRate(),
                        p1.calculateEngagementRate()
                ))
                .limit(5)
                .forEach(post -> {
                    User author = socialNetwork.getUsers().get(post.getAuthorId());
                    analysis.append(String.format("   • %s: %.1f%% (❤%d 💬%d 👁%d)\n",
                            author != null ? author.getUsername() : "Неизвестный",
                            post.calculateEngagementRate(),
                            post.getLikesCount(),
                            post.getCommentsCount(),
                            post.getViewCount()
                    ));
                });

        // Показываем в диалоге
        TextArea textArea = new TextArea(analysis.toString());
        textArea.setEditable(false);
        textArea.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");

        Stage stage = new Stage();
        stage.setTitle("Математический анализ");
        stage.setScene(new Scene(new StackPane(textArea), 700, 500));
        stage.show();
    }

    @FXML
    private void showPostEngagementDetails() {
        Post selectedPost = postsListView.getSelectionModel().getSelectedItem();
        if (selectedPost != null) {
            User author = socialNetwork.getUsers().get(selectedPost.getAuthorId());

            double engagementRate = selectedPost.calculateEngagementRate();
            double predictedEngagement = selectedPost.predictEngagement(7);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Анализ вовлеченности поста");
            alert.setHeaderText("Математический анализ поста");
            alert.setContentText(
                    String.format("Автор: %s\n\n" +
                                    "Engagement Rate: %.2f%%\n" +
                                    "   Формула: (лайки + комментарии) / просмотры * 100%%\n" +
                                    "   Расчет: (%d + %d) / %d * 100%% = %.2f%%\n\n" +
                                    "Прогноз на 7 дней: %.2f%%\n" +
                                    "   (линейная экстраполяция)\n\n" +
                                    "Статистика:\n" +
                                    "   Лайков: %d\n" +
                                    "   Комментариев: %d\n" +
                                    "   Просмотров: %d",
                            author != null ? author.getUsername() : "Неизвестный",
                            engagementRate,
                            selectedPost.getLikesCount(),
                            selectedPost.getCommentsCount(),
                            selectedPost.getViewCount(),
                            engagementRate,
                            predictedEngagement,
                            selectedPost.getLikesCount(),
                            selectedPost.getCommentsCount(),
                            selectedPost.getViewCount()
                    )
            );
            alert.showAndWait();
        }
    }

    @FXML
    private void saveStatisticsToFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить статистику");
        fileChooser.setInitialFileName("social_media_statistics_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm")) + ".txt");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt")
        );

        File file = fileChooser.showSaveDialog(statisticsBox.getScene().getWindow());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {

                writer.println("=".repeat(60));
                writer.println("СТАТИСТИКА СОЦИАЛЬНОЙ СЕТИ");
                writer.println("=".repeat(60));
                writer.println("Дата экспорта: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")));
                writer.println();

                long totalUsers = socialNetwork.getUsers().values().stream().count();
                long totalPosts = socialNetwork.getPosts().values().stream().count();
                long totalComments = socialNetwork.getComments().values().stream().count();
                long totalLikes = socialNetwork.getPosts().values().stream()
                        .mapToInt(Post::getLikesCount)
                        .sum();
                long totalFollowers = socialNetwork.getUsers().values().stream()
                        .mapToInt(user -> user.getFollowers().size())
                        .sum();
                long totalViews = socialNetwork.getPosts().values().stream()
                        .mapToInt(Post::getViewCount)
                        .sum();

                writer.println("ОБЩАЯ СТАТИСТИКА СИСТЕМЫ");
                writer.println("-".repeat(60));
                writer.println("Пользователей: " + totalUsers);
                writer.println("Постов: " + totalPosts);
                writer.println("Комментариев: " + totalComments);
                writer.println("Всего лайков: " + totalLikes);
                writer.println("Всего подписок: " + totalFollowers);
                writer.println("Всего просмотров: " + totalViews);
                writer.println();

                double avgLikesPerPost = totalPosts > 0 ? (double) totalLikes / totalPosts : 0;
                double avgCommentsPerPost = totalPosts > 0 ? (double) totalComments / totalPosts : 0;
                double avgFollowersPerUser = totalUsers > 0 ? (double) totalFollowers / totalUsers : 0;

                writer.println("СРЕДНИЕ ПОКАЗАТЕЛИ");
                writer.println("-".repeat(60));
                writer.printf("Лайков на пост: %.2f\n", avgLikesPerPost);
                writer.printf("Комментариев на пост: %.2f\n", avgCommentsPerPost);
                writer.printf("Подписчиков на пользователя: %.2f\n", avgFollowersPerUser);
                writer.println();

                Post mostLiked = socialNetwork.getMostLikedPost();
                if (mostLiked != null) {
                    User author = socialNetwork.getUsers().get(mostLiked.getAuthorId());
                    writer.println("САМЫЙ ПОПУЛЯРНЫЙ ПОСТ");
                    writer.println("-".repeat(60));
                    writer.println("Автор: " + (author != null ? author.getUsername() : "Неизвестный"));
                    writer.println("Лайков: " + mostLiked.getLikesCount());
                    writer.println("Просмотров: " + mostLiked.getViewCount());
                    writer.println("Комментариев: " + mostLiked.getCommentsCount());
                    writer.println("Дата: " + mostLiked.getCreatedAt().toLocalDate());
                    writer.println("Содержание: " +
                            (mostLiked.getContent().length() > 100 ?
                                    mostLiked.getContent().substring(0, 100) + "..." :
                                    mostLiked.getContent()));
                    writer.println();
                }

                Post mostCommented = socialNetwork.getMostCommentedPost();
                if (mostCommented != null && (mostLiked == null || !mostCommented.getId().equals(mostLiked.getId()))) {
                    User author = socialNetwork.getUsers().get(mostCommented.getAuthorId());
                    writer.println("САМЫЙ ОБСУЖДАЕМЫЙ ПОСТ");
                    writer.println("-".repeat(60));
                    writer.println("Автор: " + (author != null ? author.getUsername() : "Неизвестный"));
                    writer.println("Комментариев: " + mostCommented.getCommentsCount());
                    writer.println("Лайков: " + mostCommented.getLikesCount());
                    writer.println("Просмотров: " + mostCommented.getViewCount());
                    writer.println();
                }

                User mostPopular = socialNetwork.getUserWithMostFollowers();
                if (mostPopular != null) {
                    writer.println("САМЫЙ ПОПУЛЯРНЫЙ ПОЛЬЗОВАТЕЛЬ");
                    writer.println("-".repeat(60));
                    writer.println("Имя: " + mostPopular.getUsername());
                    writer.println("Email: " + mostPopular.getEmail());
                    writer.println("Подписчиков: " + mostPopular.getFollowers().size());
                    writer.println("Подписок: " + mostPopular.getFollowing().size());
                    writer.println("Постов: " + mostPopular.getPosts().size());
                    writer.println();
                }

                var topPosts = socialNetwork.getTrendingPosts(5);
                if (!topPosts.isEmpty()) {
                    writer.println("ТОП-5 ПОСТОВ ПО ЛАЙКАМ");
                    writer.println("-".repeat(60));
                    for (int i = 0; i < topPosts.size(); i++) {
                        Post post = topPosts.get(i);
                        User author = socialNetwork.getUsers().get(post.getAuthorId());
                        writer.printf("%d. %s\n", i + 1, author != null ? author.getUsername() : "Неизвестный");
                        writer.printf("   Лайков: %d | Просмотров: %d | Комментариев: %d\n",
                                post.getLikesCount(), post.getViewCount(), post.getCommentsCount());
                        writer.printf("   %s\n",
                                post.getContent().length() > 80 ?
                                        post.getContent().substring(0, 80) + "..." :
                                        post.getContent());
                        writer.println();
                    }
                }

                var topUsers = socialNetwork.getUsers().values().stream()
                        .sorted((u1, u2) -> u2.getFollowers().size() - u1.getFollowers().size())
                        .limit(5)
                        .collect(Collectors.toList());

                if (!topUsers.isEmpty()) {
                    writer.println("ТОП-5 ПОЛЬЗОВАТЕЛЕЙ ПО ПОДПИСЧИКАМ");
                    writer.println("-".repeat(60));
                    for (int i = 0; i < topUsers.size(); i++) {
                        User user = topUsers.get(i);
                        writer.printf("%d. %s\n", i + 1, user.getUsername());
                        writer.printf("   Подписчиков: %d | Постов: %d | Подписок: %d\n",
                                user.getFollowers().size(), user.getPosts().size(), user.getFollowing().size());
                    }
                    writer.println();
                }

                User currentUser = socialNetwork.getCurrentUser();
                if (currentUser != null) {
                    writer.println("ВАША СТАТИСТИКА");
                    writer.println("-".repeat(60));

                    int userPostsCount = currentUser.getPosts().size();
                    int userTotalLikes = currentUser.getPosts().stream()
                            .map(postId -> socialNetwork.getPosts().get(postId))
                            .filter(post -> post != null)
                            .mapToInt(Post::getLikesCount)
                            .sum();
                    int userTotalComments = currentUser.getPosts().stream()
                            .map(postId -> socialNetwork.getPosts().get(postId))
                            .filter(post -> post != null)
                            .mapToInt(Post::getCommentsCount)
                            .sum();
                    int userTotalViews = currentUser.getPosts().stream()
                            .map(postId -> socialNetwork.getPosts().get(postId))
                            .filter(post -> post != null)
                            .mapToInt(Post::getViewCount)
                            .sum();

                    writer.println("Имя: " + currentUser.getUsername());
                    writer.println("Email: " + currentUser.getEmail());
                    writer.println("Постов: " + userPostsCount);
                    writer.println("Всего лайков: " + userTotalLikes);
                    writer.println("Всего комментариев: " + userTotalComments);
                    writer.println("Всего просмотров: " + userTotalViews);
                    writer.println("Подписчиков: " + currentUser.getFollowers().size());
                    writer.println("Подписок: " + currentUser.getFollowing().size());
                    writer.println();
                }

                writer.println("=".repeat(60));
                writer.println("Конец отчета");
                writer.println("=".repeat(60));

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Статистика сохранена");
                alert.setHeaderText(null);
                alert.setContentText("Статистика успешно сохранена в файл:\n" + file.getAbsolutePath());
                alert.showAndWait();

            } catch (IOException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Ошибка");
                alert.setHeaderText("Не удалось сохранить статистику");
                alert.setContentText("Ошибка: " + e.getMessage());
                alert.showAndWait();
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void refreshAll() {
        loadUserData();
        loadAllPosts();
        loadNotifications();
        loadSuggestedUsers();
        showStatistics();
    }

    @FXML
    private void refreshStatistics() {
        showStatistics();
    }

    @FXML
    private void showFollowingPosts() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser == null) {
            showLoginAlert("Чтобы видеть ленту подписок, пожалуйста, войдите в систему.");
            return;
        }

        var followingPosts = socialNetwork.getFollowingPosts(currentUser.getId());
        if (followingPosts.isEmpty()) {
            showInfoAlert("Лента подписок", "Вы пока ни на кого не подписаны. Подпишитесь на других пользователей!");
        } else {
            postsListView.setItems(FXCollections.observableArrayList(followingPosts));
        }
    }

    private void showLoginAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Требуется вход");
        alert.setHeaderText("Вы не авторизованы");
        alert.setContentText(message + "\n\nИспользуйте демо-пользователей:\n• ivan@mail.ru / 1234\n• anna@mail.ru / 1234");
        alert.showAndWait();
    }

    private void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void loadUserData() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            followersCountLabel.setText("Подписчики: " + currentUser.getFollowers().size());
            followingCountLabel.setText("Подписки: " + currentUser.getFollowing().size());
        } else {
            usernameLabel.setText("Гость");
            followersCountLabel.setText("Подписчики: 0");
            followingCountLabel.setText("Подписки: 0");
        }
    }

    private void loadAllPosts() {
        var sortedPosts = socialNetwork.getPosts().values().stream()
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .collect(Collectors.toList());

        postsListView.setItems(FXCollections.observableArrayList(sortedPosts));
        setupPostCellFactory();
    }

    private void loadMyPosts() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser == null) {
            showLoginAlert("Чтобы видеть свои посты, пожалуйста, войдите в систему.");
            return;
        }

        var myPosts = currentUser.getPosts().stream()
                .map(postId -> socialNetwork.getPosts().get(postId))
                .filter(post -> post != null)
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .collect(Collectors.toList());

        if (myPosts.isEmpty()) {
            showInfoAlert("Мои посты", "У вас пока нет постов. Создайте свой первый пост!");
        } else {
            postsListView.setItems(FXCollections.observableArrayList(myPosts));
        }
    }

    private void loadTrendingPosts() {
        var trendingPosts = socialNetwork.getTrendingPosts(20);
        postsListView.setItems(FXCollections.observableArrayList(trendingPosts));
    }

    private void loadSuggestedUsers() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser == null) {
            suggestedUsersListView.setCellFactory(param -> new ListCell<User>() {
                @Override
                protected void updateItem(User user, boolean empty) {
                    super.updateItem(user, empty);
                    if (empty || user == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        Label userLabel = new Label(String.format("Пользователь: %s\nEmail: %s\nПодписчиков: %d | Постов: %d",
                                user.getUsername(),
                                user.getEmail(),
                                user.getFollowers().size(),
                                user.getPosts().size()));
                        userLabel.setStyle("-fx-font-size: 12px;");

                        Label loginHint = new Label("Войдите, чтобы подписаться\nПароль: 1234");
                        loginHint.setStyle("-fx-font-size: 10px; -fx-text-fill: #e74c3c;");

                        VBox vbox = new VBox(5, userLabel, loginHint);
                        vbox.setStyle("-fx-padding: 5; -fx-background-color: #f8f9fa; -fx-border-radius: 5;");
                        setGraphic(vbox);
                    }
                }
            });
            return;
        }

        List<User> suggestedUsers = socialNetwork.getSuggestedUsers(currentUser.getId(), 5);
        suggestedUsersListView.setItems(FXCollections.observableArrayList(suggestedUsers));
        suggestedUsersListView.setCellFactory(param -> new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    boolean isFollowing = currentUser.getFollowing().contains(user.getId());
                    String followText = isFollowing ? "✓ Подписан" : "Подписаться";
                    String buttonColor = isFollowing ? "#95a5a6" : "#3498db";

                    Label userLabel = new Label(String.format("%s\nПодписчиков: %d | Постов: %d",
                            user.getUsername(),
                            user.getFollowers().size(),
                            user.getPosts().size()));
                    userLabel.setStyle("-fx-font-size: 12px;");

                    Button followButton = new Button(followText);
                    followButton.setStyle(String.format("-fx-background-color: %s; -fx-text-fill: white; -fx-font-size: 11px;", buttonColor));
                    followButton.setOnAction(event -> {
                        if (isFollowing) {
                            socialNetwork.unfollowUser(currentUser.getId(), user.getId());
                        } else {
                            socialNetwork.followUser(currentUser.getId(), user.getId());
                        }
                        loadUserData();
                        loadNotifications();
                        loadSuggestedUsers();
                    });

                    VBox vbox = new VBox(5, userLabel, followButton);
                    vbox.setStyle("-fx-padding: 5;");
                    setGraphic(vbox);
                }
            }
        });
    }

    private void setupPostCellFactory() {
        postsListView.setCellFactory(param -> new ListCell<Post>() {
            @Override
            protected void updateItem(Post post, boolean empty) {
                super.updateItem(post, empty);
                if (empty || post == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    User author = socialNetwork.getUsers().get(post.getAuthorId());
                    String authorName = author != null ? author.getUsername() : "Неизвестный";

                    User currentUser = socialNetwork.getCurrentUser();
                    boolean initiallyLiked = currentUser != null && post.hasLiked(currentUser.getId());

                    String likeEmoji = initiallyLiked ? "❤" : "";

                    String postText = String.format("Автор: %s\n%s\nЛайков: %d | Комментариев: %d | Просмотров: %d | Дата: %s",
                            authorName,
                            post.getContent(),
                            post.getLikesCount(),
                            post.getCommentsCount(),
                            post.getViewCount(),
                            post.getCreatedAt().toLocalDate());

                    setText(postText);

                    setOnMouseClicked(event -> {
                        if (event.getClickCount() == 2 && post != null) {
                            openPostView(post.getId());
                        }
                    });
                }
            }
        });
    }

    private void removeLikeFromPost(UUID postId) {
        Post post = socialNetwork.getPosts().get(postId);
        User currentUser = socialNetwork.getCurrentUser();

        if (post != null && currentUser != null) {
            post.removeLike(currentUser.getId());
            socialNetwork.saveToFile();
        }
    }

    private void openPostView(UUID postId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/socialmedia/view/PostView.fxml"));
            Parent root = loader.load();

            PostController controller = loader.getController();
            controller.setPostId(postId);

            Stage stage = new Stage();
            stage.setTitle("Просмотр поста");
            stage.setScene(new Scene(root, 600, 500));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadNotifications() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser != null && currentUser.getNotifications() != null) {
            var sortedNotifications = currentUser.getNotifications().stream()
                    .sorted((n1, n2) -> n2.getTimestamp().compareTo(n1.getTimestamp()))
                    .collect(Collectors.toList());

            notificationsListView.setItems(FXCollections.observableArrayList(sortedNotifications));
            notificationsListView.setCellFactory(param -> new ListCell<Notification>() {
                @Override
                protected void updateItem(Notification notification, boolean empty) {
                    super.updateItem(notification, empty);
                    if (empty || notification == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(notification.toString());
                        if (!notification.isRead()) {
                            setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c; -fx-background-color: #fadbd8;");
                        } else {
                            setStyle("-fx-font-weight: normal; -fx-text-fill: #7f8c8d;");
                        }
                    }
                }
            });
        } else {
            notificationsListView.setItems(FXCollections.observableArrayList());
        }
    }

    @FXML
    private void generatePostsReport() {
        List<Post> allPosts = new ArrayList<>(socialNetwork.getPosts().values());
        String report = ReportGenerator.generateCombinedReport(allPosts);

        // Показываем отчет в диалоговом окне
        TextArea textArea = new TextArea(report);
        textArea.setEditable(false);

        Stage stage = new Stage();
        stage.setScene(new Scene(new StackPane(textArea), 600, 400));
        stage.setTitle("Отчет по постам");
        stage.show();
    }

    @FXML
    private void searchPosts(String query) {
        List<Post> allPosts = new ArrayList<>(socialNetwork.getPosts().values());
        List<Post> results = SearchEngine.search(allPosts, query);

        // Отображаем результаты
        postsListView.setItems(FXCollections.observableArrayList(results));
    }

    @FXML
    private void createNewPost() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser == null) {
            showLoginAlert("Чтобы создавать посты, пожалуйста, войдите в систему.");
            return;
        }

        String content = newPostTextArea.getText().trim();
        if (content.isEmpty()) {
            showInfoAlert("Создание поста", "Пожалуйста, введите текст поста.");
            return;
        }

        Post newPost = socialNetwork.createPost(currentUser.getId(), content);
        if (newPost != null) {
            newPostTextArea.clear();
            loadAllPosts();
            loadUserData();
            showInfoAlert("Успех", "Пост успешно опубликован!");
        }
    }

    @FXML
    private void likeSelectedPost() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser == null) {
            showLoginAlert("Чтобы ставить лайки, пожалуйста, войдите в систему.");
            return;
        }

        Post selectedPost = postsListView.getSelectionModel().getSelectedItem();
        if (selectedPost != null) {
            if (selectedPost.hasLiked(currentUser.getId())) {
                removeLikeFromPost(selectedPost.getId());
                showInfoAlert("Лайк", "Лайк удален!");
            } else {
                socialNetwork.likePost(selectedPost.getId(), currentUser.getId());
                showInfoAlert("Успех", "Лайк поставлен!");
            }
            loadAllPosts();
            loadNotifications();
        } else {
            showInfoAlert("Выбор поста", "Пожалуйста, выберите пост из списка.");
        }
    }

    @FXML
    private void showStatistics() {
        statisticsBox.getChildren().clear();

        // Использование Stream API для сбора статистики
        long totalUsers = socialNetwork.getUsers().values().stream().count();
        long totalPosts = socialNetwork.getPosts().values().stream().count();
        long totalComments = socialNetwork.getComments().values().stream().count();

        long totalLikes = socialNetwork.getPosts().values().stream()
                .mapToInt(Post::getLikesCount)
                .sum();

        long totalFollowers = socialNetwork.getUsers().values().stream()
                .mapToInt(user -> user.getFollowers().size())
                .sum();

        long totalViews = socialNetwork.getPosts().values().stream()
                .mapToInt(Post::getViewCount)
                .sum();

        double avgLikesPerPost = totalPosts > 0 ? (double) totalLikes / totalPosts : 0;
        double avgCommentsPerPost = totalPosts > 0 ? (double) totalComments / totalPosts : 0;
        double avgFollowersPerUser = totalUsers > 0 ? (double) totalFollowers / totalUsers : 0;

        Label statsLabel = new Label(String.format(
                "ОБЩАЯ СТАТИСТИКА СИСТЕМЫ\n" +
                        "------------------------\n" +
                        "Пользователей: %d\n" +
                        "Постов: %d\n" +
                        "Комментариев: %d\n" +
                        "Всего лайков: %d\n" +
                        "Всего подписок: %d\n" +
                        "Всего просмотров: %d\n" +
                        "------------------------\n" +
                        "СРЕДНИЕ ПОКАЗАТЕЛИ:\n" +
                        "Лайков на пост: %.1f\n" +
                        "Комментариев на пост: %.1f\n" +
                        "Подписчиков на пользователя: %.1f",
                totalUsers, totalPosts, totalComments, totalLikes, totalFollowers, totalViews,
                avgLikesPerPost, avgCommentsPerPost, avgFollowersPerUser
        ));
        statsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-padding: 5;");
        statisticsBox.getChildren().add(statsLabel);

        Post mostLiked = socialNetwork.getMostLikedPost();
        if (mostLiked != null) {
            User author = socialNetwork.getUsers().get(mostLiked.getAuthorId());
            String text = String.format("\nСАМЫЙ ПОПУЛЯРНЫЙ ПОСТ\n" +
                            "------------------------\n" +
                            "Автор: %s\n" +
                            "Лайков: %d\n" +
                            "Просмотров: %d\n" +
                            "Комментариев: %d",
                    author != null ? author.getUsername() : "Неизвестный",
                    mostLiked.getLikesCount(),
                    mostLiked.getViewCount(),
                    mostLiked.getCommentsCount()
            );
            Label label = new Label(text);
            label.setStyle("-fx-font-size: 11px; -fx-text-fill: #e74c3c; -fx-background-color: #fadbd8; -fx-padding: 5;");
            statisticsBox.getChildren().add(label);
        }

        Post mostCommented = socialNetwork.getMostCommentedPost();
        if (mostCommented != null && (mostLiked == null || !mostCommented.getId().equals(mostLiked.getId()))) {
            User author = socialNetwork.getUsers().get(mostCommented.getAuthorId());
            String text = String.format("\nСАМЫЙ ОБСУЖДАЕМЫЙ ПОСТ\n" +
                            "------------------------\n" +
                            "Автор: %s\n" +
                            "Комментариев: %d\n" +
                            "Лайков: %d\n" +
                            "Просмотров: %d",
                    author != null ? author.getUsername() : "Неизвестный",
                    mostCommented.getCommentsCount(),
                    mostCommented.getLikesCount(),
                    mostCommented.getViewCount()
            );
            Label label = new Label(text);
            label.setStyle("-fx-font-size: 11px; -fx-text-fill: #3498db; -fx-background-color: #d6eaf8; -fx-padding: 5;");
            statisticsBox.getChildren().add(label);
        }

        User mostPopular = socialNetwork.getUserWithMostFollowers();
        if (mostPopular != null) {
            String text = String.format("\nСАМЫЙ ПОПУЛЯРНЫЙ ПОЛЬЗОВАТЕЛЬ\n" +
                            "------------------------\n" +
                            "Имя: %s\n" +
                            "Подписчиков: %d\n" +
                            "Подписок: %d\n" +
                            "Постов: %d",
                    mostPopular.getUsername(),
                    mostPopular.getFollowers().size(),
                    mostPopular.getFollowing().size(),
                    mostPopular.getPosts().size()
            );
            Label label = new Label(text);
            label.setStyle("-fx-font-size: 11px; -fx-text-fill: #2ecc71; -fx-background-color: #d5f4e6; -fx-padding: 5;");
            statisticsBox.getChildren().add(label);
        }

        var topPosts = socialNetwork.getTrendingPosts(5);
        if (!topPosts.isEmpty()) {
            Label topLabel = new Label("\nТОП-5 ПОСТОВ ПО ЛАЙКАМ\n------------------------");
            topLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
            statisticsBox.getChildren().add(topLabel);

            for (int i = 0; i < topPosts.size(); i++) {
                Post post = topPosts.get(i);
                User author = socialNetwork.getUsers().get(post.getAuthorId());
                String medal = "";
                if (i == 0) medal = "1. ";
                else if (i == 1) medal = "2. ";
                else if (i == 2) medal = "3. ";

                String text = String.format("%s%d. %s\n   Лайков: %d | Просмотров: %d | Комментариев: %d",
                        medal,
                        i + 1,
                        author != null ? author.getUsername() : "Неизвестный",
                        post.getLikesCount(),
                        post.getViewCount(),
                        post.getCommentsCount());
                Label label = new Label(text);
                label.setStyle("-fx-font-size: 11px; -fx-padding: 2 0 2 10;");
                statisticsBox.getChildren().add(label);
            }
        }

        var topUsers = socialNetwork.getUsers().values().stream()
                .sorted((u1, u2) -> u2.getFollowers().size() - u1.getFollowers().size())
                .limit(5)
                .collect(Collectors.toList());

        if (!topUsers.isEmpty()) {
            Label topUsersLabel = new Label("\nТОП-5 ПОЛЬЗОВАТЕЛЕЙ\n------------------------");
            topUsersLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
            statisticsBox.getChildren().add(topUsersLabel);

            for (int i = 0; i < topUsers.size(); i++) {
                User user = topUsers.get(i);
                String medal = "";
                if (i == 0) medal = "1. ";
                else if (i == 1) medal = "2. ";
                else if (i == 2) medal = "3. ";

                String text = String.format("%s%d. %s\n   Подписчиков: %d | Постов: %d",
                        medal,
                        i + 1,
                        user.getUsername(),
                        user.getFollowers().size(),
                        user.getPosts().size());
                Label label = new Label(text);
                label.setStyle("-fx-font-size: 11px; -fx-padding: 2 0 2 10;");
                statisticsBox.getChildren().add(label);
            }
        }

        Separator separator = new Separator();
        separator.setStyle("-fx-padding: 10 0 10 0;");
        statisticsBox.getChildren().add(separator);

        Button saveStatsButton = new Button("Сохранить статистику в файл");
        saveStatsButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;");
        saveStatsButton.setOnAction(event -> saveStatisticsToFile());
        statisticsBox.getChildren().add(saveStatsButton);

        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser != null) {
            Label userStatsLabel = new Label("\nВАША СТАТИСТИКА\n------------------------");
            userStatsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
            statisticsBox.getChildren().add(userStatsLabel);

            int userPostsCount = currentUser.getPosts().size();
            int userTotalLikes = currentUser.getPosts().stream()
                    .map(postId -> socialNetwork.getPosts().get(postId))
                    .filter(post -> post != null)
                    .mapToInt(Post::getLikesCount)
                    .sum();
            int userTotalComments = currentUser.getPosts().stream()
                    .map(postId -> socialNetwork.getPosts().get(postId))
                    .filter(post -> post != null)
                    .mapToInt(Post::getCommentsCount)
                    .sum();
            int userTotalViews = currentUser.getPosts().stream()
                    .map(postId -> socialNetwork.getPosts().get(postId))
                    .filter(post -> post != null)
                    .mapToInt(Post::getViewCount)
                    .sum();

            String userStatsText = String.format(
                    "Постов: %d\n" +
                            "Всего лайков: %d\n" +
                            "Всего комментариев: %d\n" +
                            "Всего просмотров: %d\n" +
                            "Подписчиков: %d\n" +
                            "Подписок: %d",
                    userPostsCount,
                    userTotalLikes,
                    userTotalComments,
                    userTotalViews,
                    currentUser.getFollowers().size(),
                    currentUser.getFollowing().size()
            );
            Label userStats = new Label(userStatsText);
            userStats.setStyle("-fx-font-size: 11px; -fx-text-fill: #34495e; -fx-background-color: #ecf0f1; -fx-padding: 5;");
            statisticsBox.getChildren().add(userStats);
        } else {
            Label loginPrompt = new Label("ДЕМО-ДОСТУП\n------------------------\n" +
                    "Для тестирования системы\n" +
                    "используйте демо-аккаунты:\n\n" +
                    "ivan@mail.ru\n" +
                    "Пароль: 1234\n\n" +
                    "anna@mail.ru\n" +
                    "Пароль: 1234\n\n" +
                    "sergey@mail.ru\n" +
                    "Пароль: 1234\n\n" +
                    "Все пароли: 1234");
            loginPrompt.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d; -fx-background-color: #f8f9fa; -fx-padding: 10; -fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-border-radius: 5;");
            statisticsBox.getChildren().add(loginPrompt);
        }
    }

    @FXML
    private void markAllAsRead() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser != null && currentUser.getNotifications() != null) {
            currentUser.getNotifications().forEach(Notification::markAsRead);
            socialNetwork.saveToFile();
            loadNotifications();
            showInfoAlert("Уведомления", "Все уведомления помечены как прочитанные.");
        } else {
            showLoginAlert("У вас нет уведомлений или вы не авторизованы.");
        }
    }

    @FXML
    private void showCreatePost() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser == null) {
            showLoginAlert("Чтобы создавать посты, пожалуйста, войдите в систему.");
            return;
        }
        newPostTextArea.requestFocus();
    }

    @FXML
    private void showProfile() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser == null) {
            showLoginAlert("Чтобы просмотреть профиль, пожалуйста, войдите в систему.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/socialmedia/view/ProfileView.fxml"));
            Parent root = loader.load();

            ProfileController controller = loader.getController();
            controller.setProfileUserId(socialNetwork.getCurrentUserId());

            Stage stage = (Stage) usernameLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showAllPosts() {
        loadAllPosts();
    }

    @FXML
    private void showMyPosts() {
        loadMyPosts();
    }

    @FXML
    private void showTrendingPosts() {
        loadTrendingPosts();
    }

    @FXML
    private void showAllUsers() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/socialmedia/view/AllUsersView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Все пользователи");
            stage.setScene(new Scene(root, 600, 500));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void refreshSuggestedUsers() {
        loadSuggestedUsers();
    }

    @FXML
    private void logout() {
        try {
            socialNetwork.setCurrentUserId(null);

            Stage stage = (Stage) usernameLabel.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/socialmedia/view/LoginView.fxml"));
            stage.setScene(new Scene(root, 800, 600));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}