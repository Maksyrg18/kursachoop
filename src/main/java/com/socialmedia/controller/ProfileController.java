package com.socialmedia.controller;

import com.socialmedia.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProfileController {

    @FXML private Label profileUsernameLabel;
    @FXML private Label profileEmailLabel;
    @FXML private Label profileFollowersLabel;
    @FXML private Label profileFollowingLabel;
    @FXML private Label profilePostsLabel;
    @FXML private ListView<Post> userPostsListView;

    private SocialNetwork socialNetwork;
    private UUID profileUserId;

    public void setProfileUserId(UUID userId) {
        this.profileUserId = userId;
        loadProfile();
    }

    @FXML
    public void initialize() {
        socialNetwork = SocialNetwork.getInstance();

        userPostsListView.setCellFactory(param -> new ListCell<Post>() {
            @Override
            protected void updateItem(Post post, boolean empty) {
                super.updateItem(post, empty);
                if (empty || post == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(String.format("%s\n❤ %d | 💬 %d | 👁️ %d\n%s",
                            post.getContent().substring(0, Math.min(100, post.getContent().length())),
                            post.getLikesCount(),
                            post.getCommentsCount(),
                            post.getViewCount(),
                            post.getCreatedAt().toLocalDate()));
                }
            }
        });
    }

    private void loadProfile() {
        User user;
        if (profileUserId != null) {
            user = socialNetwork.getUsers().get(profileUserId);
        } else {
            user = socialNetwork.getCurrentUser();
        }

        if (user == null) return;

        profileUsernameLabel.setText(user.getUsername());
        profileEmailLabel.setText(user.getEmail());
        profileFollowersLabel.setText(String.valueOf(user.getFollowers().size()));
        profileFollowingLabel.setText(String.valueOf(user.getFollowing().size()));
        profilePostsLabel.setText(String.valueOf(user.getPosts().size()));

        // Загружаем посты пользователя с использованием Stream API
        var userPosts = user.getPosts().stream()
                .map(postId -> socialNetwork.getPosts().get(postId))
                .filter(post -> post != null)
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .collect(Collectors.toList());

        userPostsListView.setItems(FXCollections.observableArrayList(userPosts));
    }

    @FXML
    private void editProfile() {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser == null) return;

        // Диалог для редактирования имени
        TextInputDialog dialog = new TextInputDialog(currentUser.getUsername());
        dialog.setTitle("Редактирование профиля");
        dialog.setHeaderText("Измените ваше имя пользователя:");
        dialog.setContentText("Новое имя:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newUsername -> {
            if (!newUsername.trim().isEmpty()) {
                currentUser.setUsername(newUsername.trim());
                socialNetwork.saveToFile();
                loadProfile();
            }
        });
    }

    @FXML
    private void goBack() {
        try {
            Stage stage = (Stage) profileUsernameLabel.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/socialmedia/view/MainView.fxml"));
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}