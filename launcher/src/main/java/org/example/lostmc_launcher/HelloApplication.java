package org.example.lostmc_launcher;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.Objects;

public class HelloApplication extends Application {
    private double xOffset = 0;
    private double yOffset = 0;

    @Override
    public void start(Stage stage) throws IOException {
        // Загрузка шрифта (лучше делать проверку на null, чтобы не было NPE, если файл переместят)
        try {
            Font.loadFont(getClass().getResourceAsStream("/fonts/minecraft.ttf"), 14);
        } catch (Exception e) {
            System.err.println("Не удалось загрузить шрифт: " + e.getMessage());
        }

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Parent root = fxmlLoader.load();

        // Прозрачная сцена
        Scene scene = new Scene(root, 900, 600);
        scene.setFill(Color.TRANSPARENT);

        // Настройка Stage
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setTitle("LostMC");
        stage.setResizable(false);
        stage.setScene(scene);

        // Настройка перетаскивания окна
        setupWindowDragging(root, stage);

        stage.show();
    }

    private void setupWindowDragging(Parent root, Stage stage) {
        root.setOnMousePressed(event -> {
            // Разрешаем перетаскивание только если клик не по интерактивным элементам
            if (isDraggableTarget(event.getTarget())) {
                xOffset = event.getSceneX();
                yOffset = event.getSceneY();
            }
        });

        root.setOnMouseDragged(event -> {
            if (isDraggableTarget(event.getTarget())) {
                stage.setX(event.getScreenX() - xOffset);
                stage.setY(event.getScreenY() - yOffset);
            }
        });
    }

    // Метод определяет, можно ли тянуть окно за этот объект
    private boolean isDraggableTarget(Object target) {
        // Нельзя тянуть за текстовые поля, кнопки и тексты (если нужно выделение)
        // Также проверяем кнопки управления окном по ID
        boolean isControl = target instanceof TextField || target instanceof ButtonBase;
        boolean isText = target instanceof Text;

        if (isControl || isText) return false;

        if (target instanceof Node) {
            String id = ((Node) target).getId();
            // Если у объекта есть ID и это кнопки закрытия/сворачивания - тянуть нельзя
            return id == null || (!id.equals("closeButton") && !id.equals("minimizeButton"));
        }

        return true;
    }

    public static void main(String[] args) {
        launch();
    }
}