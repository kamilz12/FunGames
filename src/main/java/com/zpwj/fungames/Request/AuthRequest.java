package com.zpwj.fungames.Request;

/**
 * SOLID Principles Applied:
 * - ISP (Interface Segregation Principle): Mały, dedykowany DTO tylko dla logowania
 * - SRP (Single Responsibility Principle): Odpowiada tylko za przechowywanie danych żądania logowania
 */
public record AuthRequest(String username, String password) {
}
