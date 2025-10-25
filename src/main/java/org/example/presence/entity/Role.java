package org.example.presence.entity;



public enum Role {
    ADMIN("Administrateur"),
    USER("Utilisateur");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    // Comparer le nom de l'ENUM avec une chaîne (insensible à la casse)
    public boolean equalsIgnoreCase(String roleStr) {
        if (roleStr == null) return false;
        return this.name().equalsIgnoreCase(roleStr);
    }
}
