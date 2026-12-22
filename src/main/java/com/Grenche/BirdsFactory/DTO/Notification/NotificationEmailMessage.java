package com.Grenche.BirdsFactory.DTO.Notification;

public class NotificationEmailMessage {
    private String email;

    private String textMessage;

    private String headerMessage;

    public NotificationEmailMessage(String email, String textMessage, String headerMessage) {
        this.email = email;
        this.textMessage = textMessage;
        this.headerMessage = headerMessage;

    }

    public NotificationEmailMessage() {

    }

    public String getHeaderMessage() {
        return headerMessage;
    }

    public String getTextMessage() {
        return textMessage;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setTextMessage(String textMessage) {
        this.textMessage = textMessage;
    }

    public void setHeaderMessage(String headerMessage) {
        this.headerMessage = headerMessage;
    }
}