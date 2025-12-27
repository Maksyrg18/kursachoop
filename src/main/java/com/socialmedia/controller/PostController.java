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

public class PostController {

    @FXML private Label postTitleLabel;
    @FXML private TextArea postContentArea;
    @FXML private Label likesCountLabel;
    @FXML private Label commentsCountLabel;
    @FXML private Label viewsCountLabel;
    @FXML private ListView<Comment> commentsListView;

    private SocialNetwork socialNetwork;
    private Post currentPost;
    private UUID postId;

    public void setPostId(UUID postId) {
        this.postId = postId;
        loadPost();
    }

    @FXML
    public void initialize() {
        socialNetwork = SocialNetwork.getInstance();

        commentsListView.setCellFactory(param -> new ListCell<Comment>() {
            @Override
            protected void updateItem(Comment comment, boolean empty) {
                super.updateItem(comment, empty);
                if (empty || comment == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    User author = socialNetwork.getUsers().get(comment.getAuthorId());
                    String authorName = author != null ? author.getUsername() : "Неизвестный";
                    setText(String.format("%s: %s\n❤ %d | %s",
                            authorName,
                            comment.getContent(),
                            comment.getLikesCount(),
                            comment.getCreatedAt().toLocalDate()));
                }
            }
        });
    }

    private void loadPost() {
        if (postId == null) return;

        currentPost = socialNetwork.getPosts().get(postId);
        if (currentPost == null) return;


        currentPost.incrementViewCount();

        User author = socialNetwork.getUsers().get(currentPost.getAuthorId());
        String authorName = author != null ? author.getUsername() : "Неизвестный";

        postTitleLabel.setText("Пост от " + authorName);
        postContentArea.setText(currentPost.getContent());
        likesCountLabel.setText("❤ " + currentPost.getLikesCount());
        commentsCountLabel.setText("💬 " + currentPost.getCommentsCount());
        viewsCountLabel.setText("👁 " + currentPost.getViewCount());


        commentsListView.setItems(FXCollections.observableArrayList(currentPost.getComments()));
    }

    @FXML
    private void likePost() {
        if (currentPost != null && socialNetwork.getCurrentUserId() != null) {
            socialNetwork.likePost(currentPost.getId(), socialNetwork.getCurrentUserId());
            loadPost();
        }
    }

    @FXML
    private void showCommentDialog() {
        if (currentPost == null || socialNetwork.getCurrentUserId() == null) return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Новый комментарий");
        dialog.setHeaderText("Напишите ваш комментарий:");
        dialog.setContentText("Комментарий:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(commentText -> {
            if (!commentText.trim().isEmpty()) {
                socialNetwork.createComment(currentPost.getId(), socialNetwork.getCurrentUserId(), commentText);
                loadPost();
            }
        });
    }

    @FXML
    private void goBack() {
        try {
            Stage stage = (Stage) postTitleLabel.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/socialmedia/view/MainView.fxml"));
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}