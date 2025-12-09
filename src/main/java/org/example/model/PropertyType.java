package org.example.model;

public enum PropertyType {
    APARTMENT("Пәтер"),
    HOUSE("Үй"),
    OFFICE("Кеңсе"),
    COMMERCIAL("Коммерциялық бөлме");

    private final String displayName;

    PropertyType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

