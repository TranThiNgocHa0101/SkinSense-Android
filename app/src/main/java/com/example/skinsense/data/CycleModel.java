package com.example.skinsense.data;

import com.google.firebase.Timestamp;

public class CycleModel {
    private String documentId;
    private String userEmail;
    private String cycleName;
    private int stepCount;
    private Timestamp timestamp;

    public CycleModel() {} // required

    public CycleModel(String documentId, String userEmail, String cycleName, int stepCount, Timestamp timestamp) {
        this.documentId = documentId;
        this.userEmail = userEmail;
        this.cycleName = cycleName;
        this.stepCount = stepCount;
        this.timestamp = timestamp;
    }

    // Getters and setters ...

    public String getFormattedTime() {
        if (timestamp != null) {
            return timestamp.toDate().toString();
        } else {
            return "N/A";
        }
    }
}
