package com.example.appmonitor.ui;

import com.example.appmonitor.model.DockConfig;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class SettingsDialog extends Stage {
    private DockConfig dockConfig;
    private boolean confirmed = false;
    
    // Form fields
    private TextField cliPathField;
    
    public SettingsDialog(Stage parent, DockConfig dockConfig) {
        this.dockConfig = dockConfig;
        
        initOwner(parent);
        initModality(Modality.APPLICATION_MODAL);
        initStyle(StageStyle.UTILITY);
        setTitle("General Settings");
        setResizable(false);
        
        createUI();
        
        // Center on screen
        centerOnScreen();
    }
    
    private void createUI() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #2b2b2b;");
        
        // Title
        Label titleLabel = new Label("General Settings");
        titleLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");
        
        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        form.setStyle("-fx-background-color: #2b2b2b;");
        
        // Set column constraints for proper label sizing
        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(80);
        labelColumn.setPrefWidth(80);
        ColumnConstraints fieldColumn = new ColumnConstraints();
        fieldColumn.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelColumn, fieldColumn);
        
        // CLI Path
        Label cliPathLabel = new Label("CLI Path:");
        cliPathLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        cliPathLabel.setMinWidth(80);
        form.add(cliPathLabel, 0, 0);
        cliPathField = new TextField(dockConfig.getCliPath());
        cliPathField.setPrefWidth(300);
        cliPathField.setStyle("-fx-text-fill: white; -fx-background-color: #404040; -fx-border-color: #666666;");
        form.add(cliPathField, 1, 0);
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        buttonBox.setStyle("-fx-background-color: #2b2b2b;");
        
        Button saveButton = new Button("Save");
        saveButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 8 16; -fx-font-size: 12;");
        saveButton.setOnAction(e -> saveAndClose());
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 8 16; -fx-font-size: 12;");
        cancelButton.setOnAction(e -> close());
        
        buttonBox.getChildren().addAll(cancelButton, saveButton);
        
        root.getChildren().addAll(titleLabel, form, buttonBox);
        
        Scene scene = new Scene(root, 400, 200);
        setScene(scene);
    }
    
    private void saveAndClose() {
        // Update dock config
        dockConfig.setCliPath(cliPathField.getText() != null ? cliPathField.getText().trim() : "");
        
        confirmed = true;
        close();
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}
