package com.socialmedia.controller;

import com.socialmedia.model.SocialNetwork;
import com.socialmedia.model.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.UUID;
import java.util.stream.Collectors;

public class AllUsersController {

    @FXML
    private ListView<User> allUsersListView;

    private SocialNetwork socialNetwork;

    @FXML
    public void initialize() {
        socialNetwork = SocialNetwork.getInstance();
        loadAllUsers();
    }

    private void loadAllUsers() {
        var sortedUsers = socialNetwork.getUsers().values().stream()
                .sorted((u1, u2) -> u2.getFollowers().size() - u1.getFollowers().size())
                .collect(Collectors.toList());

        allUsersListView.setItems(FXCollections.observableArrayList(sortedUsers));
        allUsersListView.setCellFactory(param -> new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    User currentUser = socialNetwork.getCurrentUser();
                    boolean isCurrentUser = currentUser != null && currentUser.getId().equals(user.getId());
                    boolean isFollowing = currentUser != null && currentUser.getFollowing().contains(user.getId());

                    String status = isCurrentUser ? "(Вы)" : (isFollowing ? "✓ Подписан" : "Не подписан");
                    String buttonText = isCurrentUser ? "Это вы" : (isFollowing ? "Отписаться" : "Подписаться");

                    Label userInfo = new Label(String.format(
                            "%s %s\n" +
                                    "📧 %s\n" +
                                    "👥 Подписчиков: %d | Подписок: %d\n" +
                                    "📝 Постов: %d",
                            user.getUsername(),
                            status,
                            user.getEmail(),
                            user.getFollowers().size(),
                            user.getFollowing().size(),
                            user.getPosts().size()
                    ));
                    userInfo.setStyle("-fx-font-size: 12px;");

                    Button actionButton = new Button(buttonText);
                    actionButton.setDisable(isCurrentUser);
                    actionButton.setOnAction(event -> {
                        if (isFollowing) {
                            unfollowUser(user.getId());
                        } else if (!isCurrentUser) {
                            followUser(user.getId());
                        }
                        loadAllUsers();
                    });

                    setGraphic(new javafx.scene.layout.VBox(5, userInfo, actionButton));
                }
            }
        });
    }

    private void followUser(UUID userId) {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser != null) {
            socialNetwork.followUser(currentUser.getId(), userId);
        }
    }

    private void unfollowUser(UUID userId) {
        User currentUser = socialNetwork.getCurrentUser();
        if (currentUser != null) {
            currentUser.removeFollowing(userId);
            User targetUser = socialNetwork.getUsers().get(userId);
            if (targetUser != null) {
                targetUser.removeFollower(currentUser.getId());
            }
            socialNetwork.saveToFile();
        }
    }

    @FXML
    private void closeWindow() {
        Stage stage = (Stage) allUsersListView.getScene().getWindow();
        stage.close();
    }
}