package edu.academic.timetable.dto;

public record AuthResult(String token, String name, String email, String role) {}
