package com.example.appmonitor.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

public class DockConfig {
    @JsonProperty("apps")
    private List<AppConfig> apps = new ArrayList<>();
    
    @JsonProperty("dockPosition")
    private String dockPosition = "top"; // top, bottom, left, right
    
    @JsonProperty("dockX")
    private double dockX = 50.0;
    
    @JsonProperty("dockY")
    private double dockY = 50.0;
    
    @JsonProperty("cliPath")
    private String cliPath = "";
    
    @JsonProperty("showDebugWindow")
    private boolean showDebugWindow = false;
    
    // Constructors
    public DockConfig() {}
    
    // Getters and Setters
    public List<AppConfig> getApps() { return apps; }
    public void setApps(List<AppConfig> apps) { this.apps = apps; }
    
    public String getDockPosition() { return dockPosition; }
    public void setDockPosition(String dockPosition) { this.dockPosition = dockPosition; }
    
    public double getDockX() { return dockX; }
    public void setDockX(double dockX) { this.dockX = dockX; }
    
    public double getDockY() { return dockY; }
    public void setDockY(double dockY) { this.dockY = dockY; }
    
    public String getCliPath() { return cliPath; }
    public void setCliPath(String cliPath) { this.cliPath = cliPath; }
    
    public boolean isShowDebugWindow() { return showDebugWindow; }
    public void setShowDebugWindow(boolean showDebugWindow) { this.showDebugWindow = showDebugWindow; }
}
