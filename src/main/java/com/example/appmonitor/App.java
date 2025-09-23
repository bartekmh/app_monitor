package com.example.appmonitor;

import com.example.appmonitor.model.AppConfig;
import com.example.appmonitor.model.DockConfig;
import com.example.appmonitor.service.ConfigService;
import com.example.appmonitor.service.CommandService;
import com.example.appmonitor.ui.AppTile;
import com.example.appmonitor.ui.ConfigDialog;
import com.example.appmonitor.ui.SettingsDialog;
import com.example.appmonitor.ui.DebugWindow;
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
    private CommandService commandService;
    private DockConfig dockConfig;
    private DebugWindow debugWindow;
    private HBox appTilesContainer;
    private VBox appTilesContainerVertical;
    private HBox content;
    private VBox contentVertical;
    private BorderPane contentPane;
    private boolean isVerticalOrientation = false;
    
    // Perpendicular expansion panel
    private Stage expansionPanel;
    private boolean isExpanded = false;
    private Thread hideDelayThread;
    
    // UI buttons
    private Button closeButton;
    private Button gearButton;
    private Button addButtonHorizontal;
    private Button addButtonVertical;
    
    // Auto-hide functionality
    private boolean isMouseOverDock = false;

    @Override
    public void start(Stage stage) {
        configService = new ConfigService();
        commandService = new CommandService();
        dockConfig = configService.loadConfig();
        
        // Initialize debug window
        debugWindow = new DebugWindow();
        commandService.setDebugWindow(debugWindow);
        
        // Show debug window if configured
        updateDebugWindowVisibility();
        
        // Create close button (always-visible X)
        closeButton = new Button();
        Label xLabel = new Label("X");
        xLabel.setTextFill(Color.WHITE);
        xLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        closeButton.setGraphic(xLabel);
        closeButton.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        closeButton.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-min-width: 28; -fx-min-height: 24; -fx-max-width: 28; -fx-max-height: 24; -fx-alignment: center; -fx-background-radius: 0;");
        closeButton.setOnAction(e -> stage.close());
        closeButton.setVisible(false); // Initially hidden

        // Create + buttons for adding new apps (one for horizontal, one for vertical layout)
        addButtonHorizontal = new Button("+");
        addButtonHorizontal.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold; -fx-min-width: 40; -fx-min-height: 40; -fx-max-width: 40; -fx-max-height: 40; -fx-background-radius: 4;");
        addButtonHorizontal.setOnAction(e -> showConfigDialog(stage, null));
        addButtonHorizontal.setVisible(false); // Initially hidden

        addButtonVertical = new Button("+");
        addButtonVertical.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold; -fx-min-width: 40; -fx-min-height: 40; -fx-max-width: 40; -fx-max-height: 40; -fx-background-radius: 4;");
        addButtonVertical.setOnAction(e -> showConfigDialog(stage, null));
        addButtonVertical.setVisible(false); // Initially hidden
        
        // Create gear button for settings (overlay like close button)
        gearButton = new Button();
        Label gearLabel = new Label("⚙");
        gearLabel.setTextFill(Color.WHITE);
        gearLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        gearButton.setGraphic(gearLabel);
        gearButton.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        gearButton.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-min-width: 28; -fx-min-height: 24; -fx-max-width: 28; -fx-max-height: 24; -fx-alignment: center; -fx-background-radius: 0;");
        gearButton.setOnAction(e -> openSettings());
        gearButton.setVisible(false); // Initially hidden

        // Containers for app tiles (horizontal and vertical)
        appTilesContainer = new HBox(3);
        appTilesContainer.setAlignment(Pos.CENTER_LEFT);
        appTilesContainer.setPadding(new Insets(2));
        
        appTilesContainerVertical = new VBox(3);
        appTilesContainerVertical.setAlignment(Pos.CENTER);
        appTilesContainerVertical.setPadding(new Insets(2));
        
        // Load existing app tiles
        loadAppTiles();

        // Main content containers (horizontal and vertical)
        content = new HBox(2);
        content.setAlignment(Pos.CENTER_LEFT);
        content.getChildren().addAll(appTilesContainer, addButtonHorizontal);
        
        contentVertical = new VBox(2);
        contentVertical.setAlignment(Pos.CENTER);
        contentVertical.getChildren().addAll(appTilesContainerVertical, addButtonVertical);
        
        contentPane = new BorderPane();
        contentPane.setCenter(content);
        contentPane.setPadding(new Insets(3));

        // Root with overlayed close button and gear button
        StackPane root = new StackPane(contentPane, closeButton, gearButton);
        
        // Close button always in TOP_RIGHT, gear button starts in BOTTOM_RIGHT (horizontal orientation)
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        StackPane.setAlignment(gearButton, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(closeButton, new Insets(0, 0, 0, 0));
        StackPane.setMargin(gearButton, new Insets(0, 0, 0, 0));
        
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
        
        // Gear button hover behavior (similar to close button but with different colors)
        final String gearBaseStyle = "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-min-width: 28; -fx-min-height: 24; -fx-max-width: 28; -fx-max-height: 24;";
        final String gearHoverStyle = "-fx-background-color: #757575; -fx-min-width: 28; -fx-min-height: 24; -fx-max-width: 28; -fx-max-height: 24; -fx-background-radius: 0;";
        final String gearPressedStyle = "-fx-background-color: #616161; -fx-min-width: 28; -fx-min-height: 24; -fx-max-width: 28; -fx-max-height: 24; -fx-background-radius: 0;";
        
        gearButton.setStyle(gearBaseStyle);
        gearButton.setFocusTraversable(false);
        gearButton.setOnMouseEntered(e -> gearButton.setStyle(gearHoverStyle));
        gearButton.setOnMouseExited(e -> gearButton.setStyle(gearBaseStyle));
        gearButton.setOnMousePressed(e -> gearButton.setStyle(gearPressedStyle));
        gearButton.setOnMouseReleased(e -> gearButton.setStyle(gearHoverStyle));
        
        Scene scene = new Scene(root, 500, 60);

        stage.initStyle(StageStyle.UNDECORATED);
        stage.setAlwaysOnTop(true);
        stage.setScene(scene);
        
        // Add mouse enter/exit handlers for auto-hide functionality
        scene.setOnMouseEntered(e -> setMouseOverDock(true));
        scene.setOnMouseExited(e -> setMouseOverDock(false));

        enableDragAndSnap(stage);

        // Start in bottom-left corner
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        stage.setX(bounds.getMinX());
        stage.setY(bounds.getMaxY() - stage.getHeight());
        
        // Switch to vertical orientation for left docking
        switchToVerticalOrientation(stage);

        // Apply initial auto-hide state after everything is set up
        setMouseOverDock(false);

        stage.show();
    }

    private void loadAppTiles() {
        appTilesContainer.getChildren().clear();
        appTilesContainerVertical.getChildren().clear();
        
        for (AppConfig appConfig : dockConfig.getApps()) {
            // Create tile for horizontal layout
            AppTile appTileHorizontal = new AppTile(appConfig);
            appTileHorizontal.getIconButton().setOnAction(e -> showConfigDialog((Stage) appTileHorizontal.getScene().getWindow(), appConfig));
            appTileHorizontal.setScaleX(0.5); // Start with small scale
            appTileHorizontal.setScaleY(0.5); // Start with small scale
            addPerpendicularHoverHandlers(appTileHorizontal);
            appTilesContainer.getChildren().add(appTileHorizontal);
            
            // Create tile for vertical layout
            AppTile appTileVertical = new AppTile(appConfig);
            appTileVertical.getIconButton().setOnAction(e -> showConfigDialog((Stage) appTileVertical.getScene().getWindow(), appConfig));
            appTileVertical.setScaleX(0.5); // Start with small scale
            appTileVertical.setScaleY(0.5); // Start with small scale
            addPerpendicularHoverHandlers(appTileVertical);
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
            
            // Restore current mouse state (for scaling and visibility)
            updateDockAppearance();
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
            
            // Adjust window size for vertical layout (start with small size)
            stage.setWidth(30);
            stage.setHeight(Math.min(500, dockConfig.getApps().size() * 50 + 100));
            
            // For vertical orientation (left/right docking): close always TOP_RIGHT, gear in TOP_LEFT
            StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
            StackPane.setAlignment(gearButton, Pos.TOP_LEFT);
            StackPane.setMargin(closeButton, new Insets(0, 0, 0, 0));
            StackPane.setMargin(gearButton, new Insets(0, 0, 0, 0));
        }
    }
    
    private void switchToHorizontalOrientation(Stage stage) {
        if (isVerticalOrientation) {
            isVerticalOrientation = false;
            contentPane.setCenter(content);
            
            // Adjust window size for horizontal layout (start with small size)
            stage.setWidth(Math.min(500, dockConfig.getApps().size() * 50 + 100));
            stage.setHeight(30);
            
            // For horizontal orientation (top/bottom docking): close always TOP_RIGHT, gear in BOTTOM_RIGHT
            StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
            StackPane.setAlignment(gearButton, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(closeButton, new Insets(0, 0, 0, 0));
            StackPane.setMargin(gearButton, new Insets(0, 0, 0, 0));
        }
    }
    
    private void addPerpendicularHoverHandlers(AppTile appTile) {
        appTile.setOnMouseEntered(e -> {
            // Cancel any pending hide operation
            if (hideDelayThread != null) {
                hideDelayThread.interrupt();
                hideDelayThread = null;
            }
            
            // Always create new panel for each app (with correct buttons)
            showPerpendicularPanel((Stage) appTile.getScene().getWindow(), appTile);
        });
        
        appTile.setOnMouseExited(e -> {
            // Hide panel after short delay to allow moving to it or to another tile
            if (isExpanded && expansionPanel != null) {
                hidePerpendicularPanelDelayed();
            }
        });
    }
    
    private void showPerpendicularPanel(Stage mainStage, AppTile hoveredTile) {
        // Close existing panel if open
        if (isExpanded && expansionPanel != null) {
            expansionPanel.close();
        }
        
        isExpanded = true;
        
        // Create expansion panel
        expansionPanel = new Stage();
        expansionPanel.initStyle(StageStyle.UNDECORATED);
        expansionPanel.setAlwaysOnTop(true);
        
        // Get app config from hovered tile
        AppConfig appConfig = hoveredTile.getAppConfig();
        
        // Create content for expansion panel
        VBox panelContent = new VBox(5);
        panelContent.setAlignment(Pos.CENTER);
        panelContent.setPadding(new Insets(10));
        panelContent.setStyle("-fx-background-color: rgba(40,40,40,0.95); -fx-border-color: #666; -fx-border-width: 1;");
        
        // Add play button only if start command is configured
        if (appConfig.getStartCommand() != null && !appConfig.getStartCommand().trim().isEmpty()) {
            Button playButton = new Button("▶");
            playButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold; -fx-min-width: 50; -fx-min-height: 40; -fx-background-radius: 4;");
            
            // Add click handler to execute start command
            playButton.setOnAction(e -> {
                System.out.println("Play button clicked for app: " + appConfig.getName());
                commandService.executeStartCommand(appConfig, dockConfig)
                    .thenAccept(exitCode -> {
                        if (exitCode == 0) {
                            System.out.println("Start command executed successfully for: " + appConfig.getName());
                        } else {
                            System.err.println("Start command failed with exit code " + exitCode + " for: " + appConfig.getName());
                        }
                    })
                    .exceptionally(throwable -> {
                        System.err.println("Error executing start command for " + appConfig.getName() + ": " + throwable.getMessage());
                        return null;
                    });
            });
            
            panelContent.getChildren().add(playButton);
        }
        
        // Add stop button only if stop command is configured
        if (appConfig.getStopCommand() != null && !appConfig.getStopCommand().trim().isEmpty()) {
            Button stopButton = new Button("◼");
            stopButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold; -fx-min-width: 50; -fx-min-height: 40; -fx-background-radius: 4;");
            
            // Add click handler to execute stop command
            stopButton.setOnAction(e -> {
                System.out.println("Stop button clicked for app: " + appConfig.getName());
                commandService.executeStopCommand(appConfig, dockConfig)
                    .thenAccept(exitCode -> {
                        if (exitCode == 0) {
                            System.out.println("Stop command executed successfully for: " + appConfig.getName());
                        } else {
                            System.err.println("Stop command failed with exit code " + exitCode + " for: " + appConfig.getName());
                        }
                    })
                    .exceptionally(throwable -> {
                        System.err.println("Error executing stop command for " + appConfig.getName() + ": " + throwable.getMessage());
                        return null;
                    });
            });
            
            panelContent.getChildren().add(stopButton);
        }
        
        // Check if there are any buttons to show
        int buttonCount = panelContent.getChildren().size();
        if (buttonCount == 0) {
            // No commands configured - don't show panel
            isExpanded = false;
            return;
        }
        
        // Adjust panel size based on number of buttons
        int panelHeight = 20 + (buttonCount * 45) + ((buttonCount - 1) * 5); // padding + buttons + spacing
        
        Scene panelScene = new Scene(panelContent, 70, panelHeight);
        expansionPanel.setScene(panelScene);
        
        // Position panel perpendicular to main dock at the hovered tile position
        positionPerpendicularPanel(mainStage, hoveredTile);
        
        // Add hover handlers to expansion panel
        expansionPanel.getScene().setOnMouseExited(e -> hidePerpendicularPanelDelayed());
        
        // Cancel hide delay when entering expansion panel
        expansionPanel.getScene().setOnMouseEntered(e -> {
            if (hideDelayThread != null) {
                hideDelayThread.interrupt();
                hideDelayThread = null;
            }
        });
        
        expansionPanel.show();
    }
    
    private void positionPerpendicularPanel(Stage mainStage, AppTile hoveredTile) {
        double mainX = mainStage.getX();
        double mainY = mainStage.getY();
        double mainWidth = mainStage.getWidth();
        double mainHeight = mainStage.getHeight();
        
        // Get the position of the hovered tile within the main stage
        javafx.geometry.Bounds tileBounds = hoveredTile.localToScreen(hoveredTile.getBoundsInLocal());
        double tileX = tileBounds.getMinX();
        double tileY = tileBounds.getMinY();
        double tileWidth = tileBounds.getWidth();
        double tileHeight = tileBounds.getHeight();
        
        if (isVerticalOrientation) {
            // Main dock is vertical (left/right edge), show panel horizontally
            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            if (mainX < bounds.getWidth() / 2) {
                // Dock is on left side, show panel to the right
                expansionPanel.setX(mainX + mainWidth);
            } else {
                // Dock is on right side, show panel to the left
                expansionPanel.setX(mainX - 70);
            }
            // Position at the height of the hovered tile
            expansionPanel.setY(tileY + tileHeight / 2 - 30);
        } else {
            // Main dock is horizontal (top/bottom edge), show panel vertically
            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            if (mainY < bounds.getHeight() / 2) {
                // Dock is on top, show panel below
                expansionPanel.setY(mainY + mainHeight);
            } else {
                // Dock is on bottom, show panel above
                expansionPanel.setY(mainY - 60);
            }
            // Position at the horizontal position of the hovered tile
            expansionPanel.setX(tileX + tileWidth / 2 - 35);
        }
    }
    
    private void hidePerpendicularPanelDelayed() {
        // Cancel any existing hide delay thread
        if (hideDelayThread != null) {
            hideDelayThread.interrupt();
        }
        
        // Hide after 200ms delay to allow moving mouse to expansion panel or another tile
        hideDelayThread = new Thread(() -> {
            try {
                Thread.sleep(200);
                javafx.application.Platform.runLater(() -> {
                    if (expansionPanel != null) {
                        expansionPanel.hide();
                        expansionPanel = null;
                        isExpanded = false;
                        hideDelayThread = null;
                    }
                });
            } catch (InterruptedException e) {
                // Thread was interrupted - don't hide the panel
                Thread.currentThread().interrupt();
            }
        });
        hideDelayThread.start();
    }
    
    private void updateDebugWindowVisibility() {
        if (dockConfig.isShowDebugWindow()) {
            debugWindow.show();
        } else {
            debugWindow.hide();
        }
    }
    
    private void openSettings() {
        SettingsDialog dialog = new SettingsDialog((Stage) contentPane.getScene().getWindow(), dockConfig);
        dialog.showAndWait();
        
        if (dialog.isConfirmed()) {
            configService.saveConfig(dockConfig);
            updateDebugWindowVisibility(); // Update debug window visibility based on new setting
        }
    }
    
    private void setMouseOverDock(boolean mouseOver) {
        if (isMouseOverDock != mouseOver) {
            isMouseOverDock = mouseOver;
            updateDockAppearance();
        }
    }
    
    private void updateDockAppearance() {
        // Show/hide buttons based on mouse over state
        closeButton.setVisible(isMouseOverDock);
        gearButton.setVisible(isMouseOverDock);
        addButtonHorizontal.setVisible(isMouseOverDock);
        addButtonVertical.setVisible(isMouseOverDock);
        
        // Update app tiles size
        updateAppTilesSize();
        
        // Update dock size based on mouse state
        updateDockSize();
    }
    
    private void updateAppTilesSize() {
        double scale = isMouseOverDock ? 1.0 : 0.5;
        
        // Update horizontal container - all children (AppTiles and + button)
        for (int i = 0; i < appTilesContainer.getChildren().size(); i++) {
            appTilesContainer.getChildren().get(i).setScaleX(scale);
            appTilesContainer.getChildren().get(i).setScaleY(scale);
        }
        
        // Update vertical container - all children (AppTiles and + button)
        for (int i = 0; i < appTilesContainerVertical.getChildren().size(); i++) {
            appTilesContainerVertical.getChildren().get(i).setScaleX(scale);
            appTilesContainerVertical.getChildren().get(i).setScaleY(scale);
        }
    }
    
    private void updateDockSize() {
        Stage stage = (Stage) contentPane.getScene().getWindow();
        double scale = isMouseOverDock ? 1.0 : 0.5;
        
        if (isVerticalOrientation) {
            // Vertical dock - adjust width based on scale
            double baseWidth = 60;
            double newWidth = baseWidth * scale;
            stage.setWidth(newWidth);
        } else {
            // Horizontal dock - adjust height based on scale  
            double baseHeight = 60;
            double newHeight = baseHeight * scale;
            stage.setHeight(newHeight);
        }
    }
    

    public static void main(String[] args) {
        launch();
    }
}