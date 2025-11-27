package com.zpwj.fungames.frontend.security;

import com.vaadin.flow.server.VaadinSession;

import java.util.List;


public class SecurityContextHolder {
    private static final String TOKEN_ATTRIBUTE = "jwt_token";
    private static final String USERNAME_ATTRIBUTE = "username";
    private static final String ROLES_ATTRIBUTE = "user_roles";

    public static void setToken(String token) {
        VaadinSession.getCurrent().setAttribute(TOKEN_ATTRIBUTE, token);
    }

    public static String getToken() {
        VaadinSession session = VaadinSession.getCurrent();
        System.out.println("SecurityContextHolder.getToken() - session: " + (session != null ? "present" : "null"));
        String token = session != null ? (String) session.getAttribute(TOKEN_ATTRIBUTE) : null;
        System.out.println("SecurityContextHolder.getToken() - token from session: " + (token != null ? "present" : "null"));
        return token;
    }

    public static void setUsername(String username) {
        VaadinSession.getCurrent().setAttribute(USERNAME_ATTRIBUTE, username);
    }

    public static String getUsername() {
        VaadinSession session = VaadinSession.getCurrent();
        return session != null ? (String) session.getAttribute(USERNAME_ATTRIBUTE) : null;
    }

    @SuppressWarnings("unchecked")
    public static void setRoles(List<String> roles) {
        VaadinSession.getCurrent().setAttribute(ROLES_ATTRIBUTE, roles);
    }

    @SuppressWarnings("unchecked")
    public static List<String> getRoles() {
        VaadinSession session = VaadinSession.getCurrent();
        return session != null ? (List<String>) session.getAttribute(ROLES_ATTRIBUTE) : null;
    }

    public static boolean isAuthenticated() {
        String token = getToken();
        System.out.println("SecurityContextHolder.isAuthenticated() - token: " + (token != null ? "present" : "null"));
        return token != null;
    }

    public static boolean isAdmin() {
        List<String> roles = getRoles();
        return roles != null && roles.contains("ROLE_ADMIN");
    }

    public static void clear() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(TOKEN_ATTRIBUTE, null);
            session.setAttribute(USERNAME_ATTRIBUTE, null);
            session.setAttribute(ROLES_ATTRIBUTE, null);
        }
    }
}

