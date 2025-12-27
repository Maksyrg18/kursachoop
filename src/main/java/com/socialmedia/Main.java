package com.socialmedia;

import com.socialmedia.model.SocialNetwork;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        System.out.println("Запуск приложения...");
        System.out.println("Загружаем данные из файла...");


        SocialNetwork socialNetwork = SocialNetwork.getInstance();
        System.out.println("Всего пользователей в системе: " + socialNetwork.getUsers().size());
        System.out.println("Всего постов в системе: " + socialNetwork.getPosts().size());


        System.out.println("Загрузка формы входа...");
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/socialmedia/view/LoginView.fxml"));
            primaryStage.setTitle("Social Media Notifications");
            primaryStage.setScene(new Scene(root, 400, 500));
            primaryStage.show();
            System.out.println("Форма входа успешно загружена");
        } catch (Exception e) {
            System.err.println("Ошибка при загрузке формы входа: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        System.out.println("Сохранение данных...");
        SocialNetwork.getInstance().saveToFile();
        System.out.println("Приложение завершено");
    }

    public static void main(String[] args) {
        System.out.println("Инициализация приложения...");
        launch(args);
    }
}