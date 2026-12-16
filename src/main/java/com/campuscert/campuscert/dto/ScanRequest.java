package com.campuscert.campuscert.dto;

// What JavaScript sends: {"token": "49d78f86..."}
public record ScanRequest(String token) {}