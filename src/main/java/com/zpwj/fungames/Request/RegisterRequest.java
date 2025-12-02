package com.zpwj.fungames.Request;

/**
 * SOLID Principles Applied:
 * - ISP (Interface Segregation Principle): Mały, dedykowany DTO tylko dla rejestracji
 * - SRP (Single Responsibility Principle): Odpowiada tylko za przechowywanie danych żądania rejestracji
 */
public record RegisterRequest(String username, String password, String confirmPassword) {
}

