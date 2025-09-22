package com.example.appmonitor.model;

public enum AppStatus {
    STOPPED,        // szary - aplikacja wyłączona
    STARTING,       // migająca żółta - aplikacja w trakcie uruchamiania
    RUNNING,        // zielony - aplikacja działa prawidłowo
    ERROR           // czerwona - aplikacja włączona, ale nie działa poprawnie
}
