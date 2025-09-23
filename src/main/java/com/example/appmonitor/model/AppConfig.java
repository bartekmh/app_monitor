package com.example.appmonitor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AppConfig {
    @JsonProperty("id")
    private String id;
    
    @JsonProperty("name")
    private String name;
    
    
    @JsonProperty("icon")
    private String icon;
    
    @JsonProperty("startCommand")
    private String startCommand;
    
    @JsonProperty("stopCommand")
    private String stopCommand;
    
    @JsonProperty("statusCommand")
    private String statusCommand;
    
    @JsonProperty("checkInterval")
    private int checkIntervalSeconds;
    
    @JsonProperty("status")
    private AppStatus status = AppStatus.STOPPED;
    
    @JsonProperty("specificCliPath")
    private String specificCliPath = "";
    
    // Constructors
    public AppConfig() {}
    
    public AppConfig(String id, String name, String icon) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.checkIntervalSeconds = 30; // default 30 seconds
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    
    public String getStartCommand() { return startCommand; }
    public void setStartCommand(String startCommand) { this.startCommand = startCommand; }
    
    public String getStopCommand() { return stopCommand; }
    public void setStopCommand(String stopCommand) { this.stopCommand = stopCommand; }
    
    public String getStatusCommand() { return statusCommand; }
    public void setStatusCommand(String statusCommand) { this.statusCommand = statusCommand; }
    
    public int getCheckIntervalSeconds() { return checkIntervalSeconds; }
    public void setCheckIntervalSeconds(int checkIntervalSeconds) { this.checkIntervalSeconds = checkIntervalSeconds; }
    
    public AppStatus getStatus() { return status; }
    public void setStatus(AppStatus status) { this.status = status; }
    
    public String getSpecificCliPath() { return specificCliPath; }
    public void setSpecificCliPath(String specificCliPath) { this.specificCliPath = specificCliPath; }
}
