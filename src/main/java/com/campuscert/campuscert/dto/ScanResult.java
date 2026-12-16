package com.campuscert.campuscert.dto;

// What the server answers, converted to JSON automatically:
// {"status":"ok","message":"Checked in!","attendeeName":"Test Student","checkedIn":12,"registered":40}
public record ScanResult(String status, String message, String attendeeName,
                         long checkedIn, long registered) {}