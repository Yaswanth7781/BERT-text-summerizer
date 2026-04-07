package app;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SummaryUI extends Application {

    private VBox chatArea;
    private HBox loadingBox;
    private Timeline loadingAnimation;
    private ScrollPane scrollPane;

    @Override
    public void start(Stage stage) {

    
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #000000;");

        Label title = new Label("Summarizer");
        title.setFont(Font.font("Segoe UI", 24));
        title.setTextFill(Color.web("#ffffff"));
        title.setPadding(new Insets(15));
        root.setTop(title);

        chatArea = new VBox(15);
        chatArea.setPadding(new Insets(20));

        scrollPane = new ScrollPane(chatArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
            "-fx-background: #000000; " +
            "-fx-border-color: #222; " +
            "-fx-border-width: 1 0;"
        );

        root.setCenter(scrollPane);

        HBox inputContainer = new HBox(10);
        inputContainer.setPadding(new Insets(15));
        inputContainer.setStyle(
            "-fx-background-color: #000000;" +
            "-fx-border-color: #222;" +
            "-fx-border-width: 1 0 0 0;"
        );

        TextField inputField = new TextField();
        inputField.setPromptText("Type something to summarize...");
        inputField.setPrefHeight(45);
        inputField.setStyle(
            "-fx-background-color: #111;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #555;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 5 10;"
        );

        Button sendBtn = new Button("Send");
        styleSendButton(sendBtn);

        inputContainer.getChildren().addAll(inputField, sendBtn);
        HBox.setHgrow(inputField, Priority.ALWAYS);
        root.setBottom(inputContainer);

        sendBtn.setOnAction(e -> {
            String userText = inputField.getText().trim();
            if (!userText.isEmpty()) {
                addUserMessage(userText);
                inputField.clear();

                showLoadingBubble();

                new Thread(() -> {
                    try {
                        String summary = ApiClient.summarize(userText);

                        Platform.runLater(() -> {
                            hideLoadingBubble();
                            addBotMessage(summary);
                        });

                    } catch (Exception ex) {
                        Platform.runLater(() -> {
                            hideLoadingBubble();
                            addBotMessage("⚠ Error: " + ex.getMessage());
                        });
                    }
                }).start();
            }
        });

        Scene scene = new Scene(root, 900, 700);
        stage.setScene(scene);
        stage.setTitle("AI Summarizer");
        stage.show();
    }


    private void addUserMessage(String msg) {
        Label bubble = createBubble(msg, "#0055ff", "#ffffff");
        HBox box = new HBox(bubble);
        box.setAlignment(Pos.CENTER_RIGHT);
        chatArea.getChildren().add(box);
        autoScroll();
    }

    private void addBotMessage(String msg) {
        Label bubble = createBubble(msg, "#222222", "#ffffff");
        HBox box = new HBox(bubble);
        box.setAlignment(Pos.CENTER_LEFT);
        chatArea.getChildren().add(box);
        autoScroll();
    }

    private Label createBubble(String msg, String bg, String fg) {
        Label bubble = new Label(msg);
        bubble.setWrapText(true);
        bubble.setMaxWidth(600);
        bubble.setFont(Font.font("Segoe UI", 15));
        bubble.setTextFill(Color.web(fg));
        bubble.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-padding: 12 16;" +
            "-fx-background-radius: 16;"
        );
        return bubble;
    }


    private void showLoadingBubble() {
        Label loadingLabel = new Label("Summarizing...");
        loadingLabel.setWrapText(true);
        loadingLabel.setMaxWidth(600);
        loadingLabel.setFont(Font.font("Segoe UI", 15));
        loadingLabel.setTextFill(Color.web("#888"));
        loadingLabel.setStyle(
            "-fx-background-color: #111;" +
            "-fx-padding: 12 16;" +
            "-fx-background-radius: 16;" +
            "-fx-font-style: italic;"
        );

        loadingBox = new HBox(loadingLabel);
        loadingBox.setAlignment(Pos.CENTER_LEFT);
        chatArea.getChildren().add(loadingBox);
        autoScroll();

        loadingAnimation = new Timeline(
            new KeyFrame(Duration.seconds(0), e -> loadingLabel.setText("Summarizing.")),
            new KeyFrame(Duration.seconds(0.5), e -> loadingLabel.setText("Summarizing..")),
            new KeyFrame(Duration.seconds(1), e -> loadingLabel.setText("Summarizing..."))
        );
        loadingAnimation.setCycleCount(Timeline.INDEFINITE);
        loadingAnimation.play();
    }

    private void hideLoadingBubble() {
        if (loadingAnimation != null)
            loadingAnimation.stop();
        if (loadingBox != null)
            chatArea.getChildren().remove(loadingBox);
        autoScroll();
    }


    private void styleSendButton(Button btn) {
        btn.setPrefHeight(45);
        btn.setStyle(
            "-fx-background-color: #10a37f;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 0 20;"
        );

        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: #19c795;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 0 20;"
        ));

        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: #10a37f;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 0 20;"
        ));
    }

  

    private void autoScroll() {
        Platform.runLater(() ->
            scrollPane.setVvalue(1.0)
        );
    }
}
