package com.exam.model;

import java.io.Serializable;

/**
 * Role enumeration defining system permissions and access levels.
 */
public enum Role implements Serializable {
    ADMIN("Administrator"),
    STUDENT("Student");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
