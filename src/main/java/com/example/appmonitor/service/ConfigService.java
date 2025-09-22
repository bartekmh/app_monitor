package com.example.appmonitor.service;

import com.example.appmonitor.model.DockConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ConfigService {
    private static final String CONFIG_FILE = "dock_config.json";
    private final ObjectMapper objectMapper;
    
    public ConfigService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }
    
    public DockConfig loadConfig() {
        try {
            File configFile = new File(CONFIG_FILE);
            if (configFile.exists()) {
                return objectMapper.readValue(configFile, DockConfig.class);
            }
        } catch (IOException e) {
            System.err.println("Error loading config: " + e.getMessage());
        }
        return new DockConfig(); // Return default config
    }
    
    public void saveConfig(DockConfig config) {
        try {
            objectMapper.writeValue(new File(CONFIG_FILE), config);
        } catch (IOException e) {
            System.err.println("Error saving config: " + e.getMessage());
        }
    }
    
    public String getConfigPath() {
        return Paths.get(CONFIG_FILE).toAbsolutePath().toString();
    }
}
