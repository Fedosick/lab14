package ru.guu;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class App extends Application {

    private static final double CIRCLE_RADIUS = 24;
    private static final double TURNS = 3.0;
    private static final double ANIMATION_SECONDS = 7.0;

    private final DoubleProperty progress = new SimpleDoubleProperty(0);

    private Circle circle;
    private Pane animationPane;
    private Timeline animation;

    private Button startButton;
    private Button pauseButton;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        circle = new Circle(CIRCLE_RADIUS);
        circle.getStyleClass().add("circle");

        animationPane = new Pane();
        animationPane.getStyleClass().add("animation-pane");
        animationPane.getChildren().add(circle);

        statusLabel = new Label("Состояние: Ожидание");
        statusLabel.getStyleClass().add("status-label");

        startButton = new Button("Запустить спираль");
        startButton.getStyleClass().add("button");

        pauseButton = new Button("Пауза");
        pauseButton.getStyleClass().add("button");
        pauseButton.setDisable(true);

        startButton.setOnAction(event -> startAnimation());
        pauseButton.setOnAction(event -> pauseOrContinue());

        HBox controls = new HBox(12, startButton, pauseButton, statusLabel);
        controls.setAlignment(Pos.CENTER);
        controls.setPadding(new Insets(16));
        controls.getStyleClass().add("controls");

        BorderPane root = new BorderPane();
        root.setCenter(animationPane);
        root.setBottom(controls);
        root.getStyleClass().add("root");

        // Единственное свойство progress управляет всей траекторией.
        progress.addListener((observable, oldValue, newValue) -> updateCirclePosition());
        animationPane.widthProperty().addListener((obs, oldValue, newValue) -> updateCirclePosition());
        animationPane.heightProperty().addListener((obs, oldValue, newValue) -> updateCirclePosition());

        // Один объект Timeline создаётся и затем используется повторно.
        animation = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progress, 0)),
                new KeyFrame(
                        Duration.seconds(ANIMATION_SECONDS),
                        new KeyValue(progress, 1)
                )
        );
        animation.setOnFinished(event -> {
            progress.set(1);
            statusLabel.setText("Состояние: Завершено");
            pauseButton.setDisable(true);
            pauseButton.setText("Пауза");
        });

        Scene scene = new Scene(root, 760, 560);
        scene.getStylesheets().add(
                App.class.getResource("/ru/guu/styles.css").toExternalForm()
        );

        primaryStage.setTitle("Лабораторная работа №14 — Анимация и стилизация");
        primaryStage.setMinWidth(560);
        primaryStage.setMinHeight(420);
        primaryStage.setScene(scene);

        updateCirclePosition();
        primaryStage.show();
    }

    private void startAnimation() {
        // Останавливаем предыдущий запуск и возвращаем круг в исходное состояние.
        animation.stop();
        progress.set(0);
        updateCirclePosition();

        statusLabel.setText("Состояние: Выполняется");
        pauseButton.setText("Пауза");
        pauseButton.setDisable(false);

        // Для нового запуска начинаем Timeline сначала.
        animation.playFromStart();
    }

    private void pauseOrContinue() {
        if (animation.getStatus() == javafx.animation.Animation.Status.RUNNING) {
            animation.pause();
            statusLabel.setText("Состояние: Пауза");
            pauseButton.setText("Продолжить");
        } else if (animation.getStatus() == javafx.animation.Animation.Status.PAUSED) {
            // play() продолжает с сохранённого места, в отличие от playFromStart().
            animation.play();
            statusLabel.setText("Состояние: Выполняется");
            pauseButton.setText("Пауза");
        }
    }

    private void updateCirclePosition() {
        if (animationPane == null || circle == null) {
            return;
        }

        double width = animationPane.getWidth();
        double height = animationPane.getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        double t = progress.get();
        double centerX = width / 2.0;
        double centerY = height / 2.0;

        // Максимальный радиус рассчитан так, чтобы круг оставался внутри панели.
        double maxRadius = Math.max(
                8,
                Math.min(width, height) / 2.0 - CIRCLE_RADIUS - 20
        );

        double startRadius = 8;
        double radius = startRadius + (maxRadius - startRadius) * t;
        double angle = 2.0 * Math.PI * TURNS * t;

        // Координаты каждый раз вычисляются от центра, а не от прошлого положения.
        double x = centerX + radius * Math.cos(angle);
        double y = centerY + radius * Math.sin(angle);

        circle.setCenterX(x);
        circle.setCenterY(y);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
