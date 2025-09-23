package com.example.appmonitor.service;

import com.example.appmonitor.model.AppConfig;
import com.example.appmonitor.model.DockConfig;
import com.example.appmonitor.ui.DebugWindow;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

public class CommandService {
    private DebugWindow debugWindow;
    
    public void setDebugWindow(DebugWindow debugWindow) {
        this.debugWindow = debugWindow;
    }
    
    /**
     * Executes a start command for the given app configuration
     * @param appConfig The application configuration
     * @param dockConfig The dock configuration (for general CLI path)
     */
    public CompletableFuture<Integer> executeStartCommand(AppConfig appConfig, DockConfig dockConfig) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String cliPath = getEffectiveCLIPath(appConfig, dockConfig);
                String startCommand = appConfig.getStartCommand();
                
                if (startCommand == null || startCommand.trim().isEmpty()) {
                    System.err.println("No start command configured for app: " + appConfig.getName());
                    return -1;
                }
                
                ProcessBuilder processBuilder = new ProcessBuilder();
                String actualCommand;
                
                // Handle different operating systems
                if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                    // Format: cmd /c "\"C:\Path\cli.exe\" -c 'command'"
                    String formattedCommand = "\"" + cliPath + "\" -c '" + startCommand + "'";
                    actualCommand = "cmd /c " + formattedCommand;
                    processBuilder.command("cmd", "/c", formattedCommand);
                } else {
                    String fullCommand = cliPath + " -c \"" + startCommand + "\"";
                    actualCommand = "sh -c " + fullCommand;
                    processBuilder.command("sh", "-c", fullCommand);
                }
                
                System.out.println("Executing start command: " + actualCommand);
                
                // Log to debug window if available
                if (debugWindow != null) {
                    debugWindow.logCommand(appConfig.getName(), "START", actualCommand);
                }
                
                Process process = processBuilder.start();
                int exitCode = process.waitFor();
                
                System.out.println("Start command completed with exit code: " + exitCode);
                
                // Log result to debug window if available
                if (debugWindow != null) {
                    debugWindow.logCommandResult(appConfig.getName(), "START", exitCode);
                }
                
                return exitCode;
                
            } catch (IOException | InterruptedException e) {
                System.err.println("Error executing start command: " + e.getMessage());
                e.printStackTrace();
                
                // Log error to debug window if available
                if (debugWindow != null) {
                    debugWindow.logError(appConfig.getName(), "START", e.getMessage());
                }
                
                return -1;
            }
        });
    }
    
    /**
     * Executes a stop command for the given app configuration
     * @param appConfig The application configuration
     * @param dockConfig The dock configuration (for general CLI path)
     */
    public CompletableFuture<Integer> executeStopCommand(AppConfig appConfig, DockConfig dockConfig) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String cliPath = getEffectiveCLIPath(appConfig, dockConfig);
                String stopCommand = appConfig.getStopCommand();
                
                if (stopCommand == null || stopCommand.trim().isEmpty()) {
                    System.err.println("No stop command configured for app: " + appConfig.getName());
                    return -1;
                }
                
                ProcessBuilder processBuilder = new ProcessBuilder();
                String actualCommand;
                
                // Handle different operating systems
                if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                    // Format: cmd /c "\"C:\Path\cli.exe\" -c 'command'"
                    String formattedCommand = "\"" + cliPath + "\" -c '" + stopCommand + "'";
                    actualCommand = "cmd /c " + formattedCommand;
                    processBuilder.command("cmd", "/c", formattedCommand);
                } else {
                    String fullCommand = cliPath + " -c \"" + stopCommand + "\"";
                    actualCommand = "sh -c " + fullCommand;
                    processBuilder.command("sh", "-c", fullCommand);
                }
                
                System.out.println("Executing stop command: " + actualCommand);
                
                // Log to debug window if available
                if (debugWindow != null) {
                    debugWindow.logCommand(appConfig.getName(), "STOP", actualCommand);
                }
                
                Process process = processBuilder.start();
                int exitCode = process.waitFor();
                
                System.out.println("Stop command completed with exit code: " + exitCode);
                
                // Log result to debug window if available
                if (debugWindow != null) {
                    debugWindow.logCommandResult(appConfig.getName(), "STOP", exitCode);
                }
                
                return exitCode;
                
            } catch (IOException | InterruptedException e) {
                System.err.println("Error executing stop command: " + e.getMessage());
                e.printStackTrace();
                
                // Log error to debug window if available
                if (debugWindow != null) {
                    debugWindow.logError(appConfig.getName(), "STOP", e.getMessage());
                }
                
                return -1;
            }
        });
    }
    
    /**
     * Gets the effective CLI path - prioritizes specific CLI path over general one
     * @param appConfig The application configuration
     * @param dockConfig The dock configuration
     * @return The CLI path to use
     */
    private String getEffectiveCLIPath(AppConfig appConfig, DockConfig dockConfig) {
        // Priority: Specific CLI path > General CLI path > default "cmd" (Windows) or "sh" (Unix)
        if (appConfig.getSpecificCliPath() != null && !appConfig.getSpecificCliPath().trim().isEmpty()) {
            return appConfig.getSpecificCliPath().trim();
        }
        
        if (dockConfig.getCliPath() != null && !dockConfig.getCliPath().trim().isEmpty()) {
            return dockConfig.getCliPath().trim();
        }
        
        // Default CLI based on OS
        return System.getProperty("os.name").toLowerCase().contains("windows") ? "cmd" : "sh";
    }
}
