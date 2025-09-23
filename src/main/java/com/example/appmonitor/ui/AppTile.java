package com.example.appmonitor.ui;

import com.example.appmonitor.model.AppConfig;
import com.example.appmonitor.model.AppStatus;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AppTile extends VBox {
    private final AppConfig appConfig;
    private final Button iconButton;
    
    public AppTile(AppConfig appConfig) {
        this.appConfig = appConfig;
        
        // Icon button
        this.iconButton = new Button(appConfig.getIcon() != null ? appConfig.getIcon() : "?");
        iconButton.setStyle(getButtonStyle(AppStatus.STOPPED));
        iconButton.setMinSize(40, 40);
        iconButton.setMaxSize(40, 40);
        
        // Layout
        setAlignment(Pos.CENTER);
        setSpacing(2);
        getChildren().add(iconButton);
        
        updateStatus(appConfig.getStatus());
    }
    
    public void updateStatus(AppStatus status) {
        appConfig.setStatus(status);
        iconButton.setStyle(getButtonStyle(status));
    }
    
    private String getButtonStyle(AppStatus status) {
        String baseStyle = "-fx-min-width: 40; -fx-max-width: 40; -fx-min-height: 40; -fx-max-height: 40; -fx-font-size: 16; -fx-font-weight: bold; -fx-background-radius: 4;";
        
        switch (status) {
            case STOPPED:
                return baseStyle + "-fx-background-color: #666666; -fx-text-fill: white;";
            case STARTING:
                return baseStyle + "-fx-background-color: #ffaa00; -fx-text-fill: white;";
            case RUNNING:
                return baseStyle + "-fx-background-color: #00aa00; -fx-text-fill: white;";
            case ERROR:
                return baseStyle + "-fx-background-color: #aa0000; -fx-text-fill: white;";
            default:
                return baseStyle + "-fx-background-color: #666666; -fx-text-fill: white;";
        }
    }
    
    public AppConfig getAppConfig() {
        return appConfig;
    }
    
    public Button getIconButton() {
        return iconButton;
    }
}
