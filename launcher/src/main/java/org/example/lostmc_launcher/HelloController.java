package org.example.lostmc_launcher;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.lostmc_launcher.database.DatabaseException;
import org.example.lostmc_launcher.database.DatabaseManager;

public class HelloController {

    // --- Элементы UI: Формы ---
    @FXML private AnchorPane authFormPane;
    @FXML private AnchorPane regFormPane;

    // --- Элементы UI: Тексты переключения ---
    @FXML private Text authText;
    @FXML private Text regText;
    @FXML private Text errorText;

    // --- Элементы UI: Поля ввода (Авторизация) ---
    @FXML private TextField authLoginField;
    @FXML private PasswordField authPasswordField;

    // --- Элементы UI: Поля ввода (Регистрация) ---
    @FXML private TextField regLoginField;
    @FXML private TextField regEmailField;
    @FXML private PasswordField regPasswordField;
    @FXML private PasswordField regRepeatPasswordField;

    // --- Элементы UI: Управление окном ---
    @FXML private ImageView closeButton;
    @FXML private ImageView minimizeButton;

    // Флаг для проверки инициализации слушателей окна
    private boolean stageListenersInitialized = false;

    @FXML
    public void initialize() {
        // Инициализация начального состояния
        switchToAuth();
        setupWindowControlButtons();
        removeFocusFromFields();
    }

    // --- Логика Авторизации ---

    @FXML
    private void handleLogin() {
        String username = authLoginField.getText().trim();
        String password = authPasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Заполните все поля!");
            return;
        }

        try {
            if (DatabaseManager.authenticate(username, password)) {
                errorText.setVisible(false);
                System.out.println("Успешный вход: " + username);
                // TODO: Переход к основному интерфейсу
            } else {
                showError("Неверный логин или пароль");
            }
        } catch (DatabaseException e) {
            showError("Ошибка БД: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // --- Логика Регистрации ---

    @FXML
    private void handleRegister() {
        String username = regLoginField.getText().trim();
        String password = regPasswordField.getText();
        String repeatPassword = regRepeatPasswordField.getText();
        String email = regEmailField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            showError("Заполните все поля!");
            return;
        }

        if (!password.equals(repeatPassword)) {
            showError("Пароли не совпадают");
            return;
        }

        if (!isValidEmail(email)) {
            showError("Некорректный email");
            return;
        }

        try {
            if (DatabaseManager.registerUser(username, password, email)) {
                showError("Регистрация успешна! Теперь войдите.");
                switchToAuth(); // Перекидываем пользователя на вход после успеха
            } else {
                showError("Ошибка регистрации (пользователь существует?)");
            }
        } catch (DatabaseException e) {
            showError(e.getMessage());
        }
    }

    // --- Переключение вкладок ---

    @FXML
    private void handleAuthClick(MouseEvent event) {
        switchToAuth();
    }

    @FXML
    private void handleRegClick(MouseEvent event) {
        switchToReg();
    }

    private void switchToAuth() {
        updateTabStyles(authText, regText);
        togglePanes(authFormPane, regFormPane);
        errorText.setVisible(false);
        removeFocusFromFields();
    }

    private void switchToReg() {
        updateTabStyles(regText, authText);
        togglePanes(regFormPane, authFormPane);
        errorText.setVisible(false);
        removeFocusFromFields();
    }

    private void updateTabStyles(Text active, Text inactive) {
        active.getStyleClass().setAll("tab-active");
        inactive.getStyleClass().setAll("tab-inactive");
    }

    private void togglePanes(AnchorPane show, AnchorPane hide) {
        show.setVisible(true);
        show.setManaged(true);
        hide.setVisible(false);
        hide.setManaged(false);
    }

    // --- Утилиты ---

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisible(true);
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    }

    private void removeFocusFromFields() {
        Platform.runLater(() -> {
            Scene scene = authFormPane.getScene();
            if (scene != null) {
                // Фокус на корневой узел, чтобы убрать курсор из полей
                Node root = scene.getRoot();
                if (root != null) root.requestFocus();
            }
        });
    }

    // --- Управление окном (Закрыть / Свернуть) ---

    private void setupWindowControlButtons() {
        // Кнопка закрытия
        closeButton.setOnMouseClicked(e -> Platform.exit());
        setupHoverEffect(closeButton);

        // Кнопка сворачивания
        minimizeButton.setOnMouseClicked(this::handleMinimize);
        setupHoverEffect(minimizeButton);
    }

    private void setupHoverEffect(ImageView button) {
        button.setOnMouseEntered(e -> {
            button.setOpacity(0.8);
            button.setCursor(Cursor.HAND);
        });
        button.setOnMouseExited(e -> {
            button.setOpacity(1.0);
            button.setCursor(Cursor.DEFAULT);
        });
    }

    private void handleMinimize(MouseEvent event) {
        Stage stage = (Stage) minimizeButton.getScene().getWindow();

        // Инициализируем слушатель восстановления окна только один раз
        if (!stageListenersInitialized) {
            stage.iconifiedProperty().addListener((obs, wasIconified, isNowIconified) -> {
                if (!isNowIconified) {
                    stage.setOpacity(1.0);
                }
            });
            stageListenersInitialized = true;
        }

        // Анимация исчезновения
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(stage.opacityProperty(), 1.0)),
                new KeyFrame(Duration.millis(300), new KeyValue(stage.opacityProperty(), 0.0))
        );

        timeline.setOnFinished(e -> {
            stage.setIconified(true);
            // Важно: сразу после сворачивания (пока окно не видно) вернуть прозрачность,
            // чтобы при клике на иконку в панели задач оно появилось сразу, а не плавно из 0
            // (или оставить 0, если хочешь плавное появление, но это сложнее обрабатывать)
        });
        timeline.play();
    }
}