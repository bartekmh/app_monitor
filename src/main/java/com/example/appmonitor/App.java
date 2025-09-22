package com.example.appmonitor;

import com.example.appmonitor.model.AppConfig;
import com.example.appmonitor.model.DockConfig;
import com.example.appmonitor.service.ConfigService;
import com.example.appmonitor.ui.AppTile;
import com.example.appmonitor.ui.ConfigDialog;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class App extends Application {

    private double dragOffsetX;
    private double dragOffsetY;
    private ConfigService configService;
    private DockConfig dockConfig;
    private HBox appTilesContainer;
    private VBox appTilesContainerVertical;
    private HBox content;
    private VBox contentVertical;
    private BorderPane contentPane;
    private boolean isVerticalOrientation = false;

    @Override
    public void start(Stage stage) {
        configService = new ConfigService();
        dockConfig = configService.loadConfig();
        
        // Create close button (always-visible X)
        Button closeButton = new Button();
        Label xLabel = new Label("X");
        xLabel.setTextFill(Color.WHITE);
        xLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        closeButton.setGraphic(xLabel);
        closeButton.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        closeButton.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-min-width: 28; -fx-min-height: 24; -fx-max-width: 28; -fx-max-height: 24; -fx-alignment: center; -fx-background-radius: 0;");
        closeButton.setOnAction(e -> stage.close());

        // Create + buttons for adding new apps (one for horizontal, one for vertical layout)
        Button addButtonHorizontal = new Button("+");
        addButtonHorizontal.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold; -fx-min-width: 40; -fx-min-height: 40; -fx-max-width: 40; -fx-max-height: 40; -fx-background-radius: 4;");
        addButtonHorizontal.setOnAction(e -> showConfigDialog(stage, null));
        
        Button addButtonVertical = new Button("+");
        addButtonVertical.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold; -fx-min-width: 40; -fx-min-height: 40; -fx-max-width: 40; -fx-max-height: 40; -fx-background-radius: 4;");
        addButtonVertical.setOnAction(e -> showConfigDialog(stage, null));

        // Containers for app tiles (horizontal and vertical)
        appTilesContainer = new HBox(5);
        appTilesContainer.setAlignment(Pos.CENTER_LEFT);
        appTilesContainer.setPadding(new Insets(5));
        
        appTilesContainerVertical = new VBox(5);
        appTilesContainerVertical.setAlignment(Pos.CENTER);
        appTilesContainerVertical.setPadding(new Insets(5));
        
        // Load existing app tiles
        loadAppTiles();

        // Main content containers (horizontal and vertical)
        content = new HBox(5);
        content.setAlignment(Pos.CENTER_LEFT);
        content.getChildren().addAll(appTilesContainer, addButtonHorizontal);
        
        contentVertical = new VBox(5);
        contentVertical.setAlignment(Pos.CENTER);
        contentVertical.getChildren().addAll(appTilesContainerVertical, addButtonVertical);
        
        contentPane = new BorderPane();
        contentPane.setCenter(content);
        contentPane.setPadding(new Insets(6));

        // Root with overlayed close button in top-right, without margins (flush to edge)
        StackPane root = new StackPane(contentPane, closeButton);
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        root.setStyle("-fx-background-color: rgba(30,30,30,0.9); -fx-border-color: #444; -fx-border-width: 1; -fx-text-fill: white;");

        // Native-like close button behavior (transparent by default, red on hover, darker red pressed)
        final String baseStyle = "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-min-width: 28; -fx-min-height: 24; -fx-max-width: 28; -fx-max-height: 24;";
        final String hoverStyle = "-fx-background-color: #e81123; -fx-min-width: 28; -fx-min-height: 24; -fx-max-width: 28; -fx-max-height: 24; -fx-background-radius: 0;";
        final String pressedStyle = "-fx-background-color: #c50f1f; -fx-min-width: 28; -fx-min-height: 24; -fx-max-width: 28; -fx-max-height: 24; -fx-background-radius: 0;";

        closeButton.setStyle(baseStyle);
        closeButton.setFocusTraversable(false);
        closeButton.setOnMouseEntered(e -> closeButton.setStyle(hoverStyle));
        closeButton.setOnMouseExited(e -> closeButton.setStyle(baseStyle));
        closeButton.setOnMousePressed(e -> closeButton.setStyle(pressedStyle));
        closeButton.setOnMouseReleased(e -> closeButton.setStyle(hoverStyle));
        
        Scene scene = new Scene(root, 500, 60);

        stage.initStyle(StageStyle.UNDECORATED);
        stage.setAlwaysOnTop(true);
        stage.setScene(scene);

        enableDragAndSnap(stage);

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        stage.setX(bounds.getMinX() + 50);
        stage.setY(bounds.getMinY() + 50);

        stage.show();
    }

    private void loadAppTiles() {
        appTilesContainer.getChildren().clear();
        appTilesContainerVertical.getChildren().clear();
        
        for (AppConfig appConfig : dockConfig.getApps()) {
            // Create tile for horizontal layout
            AppTile appTileHorizontal = new AppTile(appConfig);
            appTileHorizontal.getIconButton().setOnAction(e -> showConfigDialog((Stage) appTileHorizontal.getScene().getWindow(), appConfig));
            appTilesContainer.getChildren().add(appTileHorizontal);
            
            // Create tile for vertical layout
            AppTile appTileVertical = new AppTile(appConfig);
            appTileVertical.getIconButton().setOnAction(e -> showConfigDialog((Stage) appTileVertical.getScene().getWindow(), appConfig));
            appTilesContainerVertical.getChildren().add(appTileVertical);
        }
    }

    private void showConfigDialog(Stage parent, AppConfig appConfig) {
        ConfigDialog dialog = new ConfigDialog(parent, appConfig);
        dialog.showAndWait();
        
        if (dialog.isConfirmed()) {
            AppConfig newAppConfig = dialog.getAppConfig();
            
            if (appConfig == null) {
                // Add new app
                dockConfig.getApps().add(newAppConfig);
            } else {
                // Update existing app
                int index = dockConfig.getApps().indexOf(appConfig);
                if (index >= 0) {
                    dockConfig.getApps().set(index, newAppConfig);
                }
            }
            
            // Save config and reload tiles
            configService.saveConfig(dockConfig);
            loadAppTiles();
        }
    }

    private void enableDragAndSnap(Stage stage) {
        stage.getScene().setOnMousePressed(e -> {
            dragOffsetX = e.getScreenX() - stage.getX();
            dragOffsetY = e.getScreenY() - stage.getY();
        });

        stage.getScene().setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - dragOffsetX);
            stage.setY(e.getScreenY() - dragOffsetY);
        });

        stage.getScene().setOnMouseReleased(e -> snapToEdge(stage));
    }

    private void snapToEdge(Stage stage) {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double x = stage.getX();
        double y = stage.getY();
        double w = stage.getWidth();
        double h = stage.getHeight();

        double leftDist = Math.abs(x - bounds.getMinX());
        double rightDist = Math.abs((x + w) - bounds.getMaxX());
        double topDist = Math.abs(y - bounds.getMinY());
        double bottomDist = Math.abs((y + h) - bounds.getMaxY());

        double min = Math.min(Math.min(leftDist, rightDist), Math.min(topDist, bottomDist));
        if (min == leftDist) {
            // Docking to left - switch to vertical
            switchToVerticalOrientation(stage);
            stage.setX(bounds.getMinX());
            stage.setY(Math.max(bounds.getMinY(), Math.min(y, bounds.getMaxY() - stage.getHeight())));
        } else if (min == rightDist) {
            // Docking to right - switch to vertical
            switchToVerticalOrientation(stage);
            stage.setX(bounds.getMaxX() - stage.getWidth());
            stage.setY(Math.max(bounds.getMinY(), Math.min(y, bounds.getMaxY() - stage.getHeight())));
        } else if (min == topDist) {
            // Docking to top - switch to horizontal
            switchToHorizontalOrientation(stage);
            stage.setY(bounds.getMinY());
            stage.setX(Math.max(bounds.getMinX(), Math.min(x, bounds.getMaxX() - stage.getWidth())));
        } else {
            // Docking to bottom - switch to horizontal
            switchToHorizontalOrientation(stage);
            stage.setY(bounds.getMaxY() - stage.getHeight());
            stage.setX(Math.max(bounds.getMinX(), Math.min(x, bounds.getMaxX() - stage.getWidth())));
        }
    }
    
    private void switchToVerticalOrientation(Stage stage) {
        if (!isVerticalOrientation) {
            isVerticalOrientation = true;
            contentPane.setCenter(contentVertical);
            
            // Adjust window size for vertical layout
            stage.setWidth(60);
            stage.setHeight(Math.min(500, dockConfig.getApps().size() * 50 + 100));
        }
    }
    
    private void switchToHorizontalOrientation(Stage stage) {
        if (isVerticalOrientation) {
            isVerticalOrientation = false;
            contentPane.setCenter(content);
            
            // Adjust window size for horizontal layout
            stage.setWidth(Math.min(500, dockConfig.getApps().size() * 50 + 100));
            stage.setHeight(60);
        }
    }

    public static void main(String[] args) {
        launch();
    }
}