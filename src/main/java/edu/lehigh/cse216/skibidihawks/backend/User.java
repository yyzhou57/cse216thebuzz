package edu.lehigh.cse216.skibidihawks.backend;

import java.time.Instant;

public class User {
    private int userId;
    private String name;
    private String email;
    private String googleId;
    private Instant createdAt;
    private String genderIdentity;
    private String sexualOrientation;
    private String note;

    // Constructor with all fields
    public User(int userId, String name, String email, String googleId, Instant createdAt,
                String genderIdentity, String sexualOrientation, String note) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.googleId = googleId;
        this.createdAt = createdAt;
        this.genderIdentity = genderIdentity;
        this.sexualOrientation = sexualOrientation;
        this.note = note;
    }

    // Constructor for OAuth without profile fields
    public User(int userId, String name, String email, String googleId, Instant createdAt) {
        this(userId, name, email, googleId, createdAt, null, null, null);
    }

    // Alternate constructor for backwards compatibility
    public User(int userId, String name, String email, String genderIdentity, String sexualOrientation, String note) {
        this(userId, name, email, null, Instant.now(), genderIdentity, sexualOrientation, note);
    }

    // Basic constructor
    public User(int userId, String name, String email) {
        this(userId, name, email, null, Instant.now(), null, null, null);
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getGoogleId() {
        return googleId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getGenderIdentity() {
        return genderIdentity;
    }

    public String getSexualOrientation() {
        return sexualOrientation;
    }

    public String getNote() {
        return note;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setGoogleId(String googleId) {
        this.googleId = googleId;
    }

    public void setGenderIdentity(String genderIdentity) {
        this.genderIdentity = genderIdentity;
    }

    public void setSexualOrientation(String sexualOrientation) {
        this.sexualOrientation = sexualOrientation;
    }

    public void setNote(String note) {
        this.note = note;
    }

    @Override
    public String toString() {
        return String.format("User[userId=%d, name='%s', email='%s', googleId='%s', genderIdentity='%s', sexualOrientation='%s']",
                userId, name, email, googleId, genderIdentity, sexualOrientation);
    }
}