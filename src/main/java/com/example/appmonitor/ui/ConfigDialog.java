package com.example.appmonitor.ui;

import com.example.appmonitor.model.AppConfig;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.geometry.Rectangle2D;

public class ConfigDialog extends Stage {
    private AppConfig appConfig;
    private boolean confirmed = false;
    
    // Form fields
    private TextField nameField;
    private TextField iconField;
    private TextArea startCommandField;
    private TextArea stopCommandField;
    private TextArea statusCommandField;
    private TextField specificCliPathField;
    private Spinner<Integer> intervalSpinner;
    
    // UI components
    private Button saveButton;
    
    public ConfigDialog(Stage parent, AppConfig appConfig) {
        this.appConfig = appConfig != null ? appConfig : new AppConfig();
        
        initOwner(parent);
        initModality(Modality.APPLICATION_MODAL);
        initStyle(StageStyle.UTILITY);
        setTitle("Configure Application");
        setResizable(true);
        
        createUI();
        
        // Center on screen
        centerOnScreen();
    }
    
    private void createUI() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #2b2b2b;");
        
        // Title
        Label titleLabel = new Label("Application Configuration");
        titleLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");
        
        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        form.setStyle("-fx-background-color: #2b2b2b;");
        
        // Set column constraints for responsive design
        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(120);
        labelColumn.setPrefWidth(150);
        
        ColumnConstraints fieldColumn = new ColumnConstraints();
        fieldColumn.setHgrow(Priority.ALWAYS);
        fieldColumn.setFillWidth(true);
        
        form.getColumnConstraints().addAll(labelColumn, fieldColumn);
        
        // Name (Required field)
        Label nameLabel = new Label("Name *:");
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12; -fx-font-weight: bold;");
        form.add(nameLabel, 0, 0);
        nameField = new TextField(appConfig.getName());
        nameField.setMaxWidth(Double.MAX_VALUE);
        nameField.setStyle("-fx-text-fill: white; -fx-background-color: #404040; -fx-border-color: #666666;");
        GridPane.setHgrow(nameField, Priority.ALWAYS);
        form.add(nameField, 1, 0);
        
        // Icon
        Label iconLabel = new Label("Icon:");
        iconLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        form.add(iconLabel, 0, 1);
        iconField = new TextField(appConfig.getIcon());
        iconField.setMaxWidth(Double.MAX_VALUE);
        iconField.setStyle("-fx-text-fill: white; -fx-background-color: #404040; -fx-border-color: #666666;");
        GridPane.setHgrow(iconField, Priority.ALWAYS);
        form.add(iconField, 1, 1);
        
        // Start Command
        Label startLabel = new Label("Start Command:");
        startLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        form.add(startLabel, 0, 2);
        startCommandField = new TextArea(appConfig.getStartCommand());
        startCommandField.setMaxWidth(Double.MAX_VALUE);
        startCommandField.setPrefRowCount(4);
        startCommandField.setWrapText(true);
        startCommandField.setEditable(true);
        startCommandField.setStyle("-fx-text-fill: white; -fx-background-color: #404040; -fx-border-color: #666666; -fx-control-inner-background: #404040;");
        GridPane.setHgrow(startCommandField, Priority.ALWAYS);
        form.add(startCommandField, 1, 2);
        
        // Stop Command
        Label stopLabel = new Label("Stop Command:");
        stopLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        form.add(stopLabel, 0, 3);
        stopCommandField = new TextArea(appConfig.getStopCommand());
        stopCommandField.setMaxWidth(Double.MAX_VALUE);
        stopCommandField.setPrefRowCount(4);
        stopCommandField.setWrapText(true);
        stopCommandField.setEditable(true);
        stopCommandField.setStyle("-fx-text-fill: white; -fx-background-color: #404040; -fx-border-color: #666666; -fx-control-inner-background: #404040;");
        GridPane.setHgrow(stopCommandField, Priority.ALWAYS);
        form.add(stopCommandField, 1, 3);
        
        // Status Command
        Label statusLabel = new Label("Status Command:");
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        form.add(statusLabel, 0, 4);
        statusCommandField = new TextArea(appConfig.getStatusCommand());
        statusCommandField.setMaxWidth(Double.MAX_VALUE);
        statusCommandField.setPrefRowCount(4);
        statusCommandField.setWrapText(true);
        statusCommandField.setEditable(true);
        statusCommandField.setStyle("-fx-text-fill: white; -fx-background-color: #404040; -fx-border-color: #666666; -fx-control-inner-background: #404040;");
        GridPane.setHgrow(statusCommandField, Priority.ALWAYS);
        form.add(statusCommandField, 1, 4);
        
        // Specific CLI Path
        Label specificCliPathLabel = new Label("Specific CLI Path:");
        specificCliPathLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        form.add(specificCliPathLabel, 0, 5);
        specificCliPathField = new TextField(appConfig.getSpecificCliPath());
        specificCliPathField.setMaxWidth(Double.MAX_VALUE);
        specificCliPathField.setStyle("-fx-text-fill: white; -fx-background-color: #404040; -fx-border-color: #666666;");
        GridPane.setHgrow(specificCliPathField, Priority.ALWAYS);
        form.add(specificCliPathField, 1, 5);
        
        // Check Interval
        Label intervalLabel = new Label("Check Interval (seconds):");
        intervalLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        form.add(intervalLabel, 0, 6);
        intervalSpinner = new Spinner<>(5, 300, appConfig.getCheckIntervalSeconds());
        intervalSpinner.setPrefWidth(100);
        intervalSpinner.setStyle("-fx-text-fill: white; -fx-background-color: #404040; -fx-border-color: #666666;");
        form.add(intervalSpinner, 1, 6);
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        buttonBox.setStyle("-fx-background-color: #2b2b2b;");
        
        saveButton = new Button("Save");
        updateSaveButtonStyle();
        saveButton.setOnAction(e -> saveAndClose());
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 8 16; -fx-font-size: 12;");
        cancelButton.setOnAction(e -> close());
        
        buttonBox.getChildren().addAll(cancelButton, saveButton);
        
        // Add listener to name field to update button style
        nameField.textProperty().addListener((observable, oldValue, newValue) -> updateSaveButtonStyle());
        
        // Set VBox growth priorities
        VBox.setVgrow(form, Priority.ALWAYS);
        
        root.getChildren().addAll(titleLabel, form, buttonBox);
        
        // Calculate 50% of screen size
        Rectangle2D primaryScreenBounds = Screen.getPrimary().getVisualBounds();
        double screenWidth = primaryScreenBounds.getWidth();
        double screenHeight = primaryScreenBounds.getHeight();
        double windowWidth = screenWidth * 0.5;
        double windowHeight = screenHeight * 0.5;
        
        Scene scene = new Scene(root, windowWidth, windowHeight);
        setScene(scene);
    }
    
    private void updateSaveButtonStyle() {
        String name = nameField.getText();
        boolean isNameValid = name != null && !name.trim().isEmpty();
        
        if (isNameValid) {
            // Green when valid
            saveButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 8 16; -fx-font-size: 12;");
            saveButton.setDisable(false);
        } else {
            // Gray when invalid
            saveButton.setStyle("-fx-background-color: #808080; -fx-text-fill: #cccccc; -fx-padding: 8 16; -fx-font-size: 12;");
            saveButton.setDisable(true);
        }
    }
    
    private void saveAndClose() {
        // Validate required field (name)
        String name = nameField.getText();
        if (name == null || name.trim().isEmpty()) {
            return; // Button should be disabled, but just in case
        }
        
        // Update app config - only name is required, others are optional
        appConfig.setName(name.trim());
        appConfig.setIcon(iconField.getText() != null ? iconField.getText().trim() : "");
        appConfig.setStartCommand(startCommandField.getText() != null ? startCommandField.getText().trim() : "");
        appConfig.setStopCommand(stopCommandField.getText() != null ? stopCommandField.getText().trim() : "");
        appConfig.setStatusCommand(statusCommandField.getText() != null ? statusCommandField.getText().trim() : "");
        appConfig.setSpecificCliPath(specificCliPathField.getText() != null ? specificCliPathField.getText().trim() : "");
        appConfig.setCheckIntervalSeconds(intervalSpinner.getValue());
        
        // Generate ID if new
        if (appConfig.getId() == null || appConfig.getId().isEmpty()) {
            appConfig.setId("app_" + System.currentTimeMillis());
        }
        
        confirmed = true;
        close();
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validation Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public AppConfig getAppConfig() {
        return confirmed ? appConfig : null;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}
