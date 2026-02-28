package controllers;

public class ForumItem {
    private String icon;
    private String title;
    private String author;
    private String date;
    private int responses;
    private int views;
    private String lastMessage;

    public ForumItem(String icon, String title, String author, String date,
                     int responses, int views, String lastMessage) {
        this.icon = icon;
        this.title = title;
        this.author = author;
        this.date = date;
        this.responses = responses;
        this.views = views;
        this.lastMessage = lastMessage;
    }

    // Getters
    public String getIcon() { return icon; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getDate() { return date; }
    public int getResponses() { return responses; }
    public int getViews() { return views; }
    public String getLastMessage() { return lastMessage; }
}