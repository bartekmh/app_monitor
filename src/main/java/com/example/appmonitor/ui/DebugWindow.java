package com.example.appmonitor.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DebugWindow {
    private Stage debugStage;
    private TextArea debugTextArea;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    public DebugWindow() {
        createDebugWindow();
    }
    
    private void createDebugWindow() {
        debugStage = new Stage();
        debugStage.setTitle("Debug Console - App Monitor");
        debugStage.setAlwaysOnTop(false);
        
        // Create text area for debug output
        debugTextArea = new TextArea();
        debugTextArea.setEditable(false);
        debugTextArea.setPrefRowCount(20);
        debugTextArea.setPrefColumnCount(80);
        debugTextArea.setStyle(
            "-fx-font-family: 'Consolas', 'Monaco', 'Courier New', monospace; " +
            "-fx-font-size: 12px; " +
            "-fx-background-color: #1e1e1e; " +
            "-fx-text-fill: #d4d4d4; " +
            "-fx-control-inner-background: #1e1e1e;"
        );
        
        // Make text area scrollable
        ScrollPane scrollPane = new ScrollPane(debugTextArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        
        // Create layout
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(10));
        layout.getChildren().add(scrollPane);
        
        // Create scene
        Scene scene = new Scene(layout, 800, 600);
        debugStage.setScene(scene);
        
        // Add initial message
        appendLog("Debug console initialized");
        
        // Handle window close
        debugStage.setOnCloseRequest(e -> {
            debugStage.hide();
            e.consume(); // Prevent actual closing, just hide
        });
    }
    
    public void show() {
        if (debugStage != null) {
            debugStage.show();
            debugStage.toFront();
        }
    }
    
    public void hide() {
        if (debugStage != null) {
            debugStage.hide();
        }
    }
    
    public boolean isShowing() {
        return debugStage != null && debugStage.isShowing();
    }
    
    public void appendLog(String message) {
        if (debugTextArea != null) {
            Platform.runLater(() -> {
                String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
                String logEntry = "[" + timestamp + "] " + message + "\n";
                debugTextArea.appendText(logEntry);
                
                // Auto-scroll to bottom
                debugTextArea.setScrollTop(Double.MAX_VALUE);
            });
        }
    }
    
    public void logCommand(String appName, String commandType, String fullCommand) {
        appendLog("EXECUTING " + commandType.toUpperCase() + " for '" + appName + "': " + fullCommand);
    }
    
    public void logCommandResult(String appName, String commandType, int exitCode) {
        String status = exitCode == 0 ? "SUCCESS" : "FAILED";
        appendLog(commandType.toUpperCase() + " " + status + " for '" + appName + "' (exit code: " + exitCode + ")");
    }
    
    public void logError(String appName, String commandType, String error) {
        appendLog("ERROR in " + commandType.toUpperCase() + " for '" + appName + "': " + error);
    }
    
    public void clear() {
        if (debugTextArea != null) {
            Platform.runLater(() -> debugTextArea.clear());
        }
    }
}
