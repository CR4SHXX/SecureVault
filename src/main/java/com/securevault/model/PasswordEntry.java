package com.securevault.model;

public class PasswordEntry {
    private int entryId;
    private int userId;
    private String siteName;
    private String emailUsername;
    private String password;
    private int strengthScore;

    public PasswordEntry() {}

    public PasswordEntry(int userId, String siteName, String emailUsername, String password, int strengthScore) {
        this.userId = userId;
        this.siteName = siteName;
        this.emailUsername = emailUsername;
        this.password = password;
        this.strengthScore = strengthScore;
    }

    public PasswordEntry(int entryId, int userId, String siteName, String emailUsername, String password, int strengthScore) {
        this.entryId = entryId;
        this.userId = userId;
        this.siteName = siteName;
        this.emailUsername = emailUsername;
        this.password = password;
        this.strengthScore = strengthScore;
    }

    public int getEntryId() { return entryId; }
    public void setEntryId(int entryId) { this.entryId = entryId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }

    public String getEmailUsername() { return emailUsername; }
    public void setEmailUsername(String emailUsername) { this.emailUsername = emailUsername; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getStrengthScore() { return strengthScore; }
    public void setStrengthScore(int strengthScore) { this.strengthScore = strengthScore; }
}
