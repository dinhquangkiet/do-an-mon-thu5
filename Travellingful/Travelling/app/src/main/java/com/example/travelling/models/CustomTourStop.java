package com.example.travelling.models;

public class CustomTourStop {
    private String title;
    private String timeLabel;
    private String note;

    public CustomTourStop(String title, String timeLabel, String note) {
        this.title = title;
        this.timeLabel = timeLabel;
        this.note = note;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public void setTimeLabel(String timeLabel) {
        this.timeLabel = timeLabel;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
