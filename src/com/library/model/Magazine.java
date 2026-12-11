package com.library.model;

public class Magazine extends LibraryItem {
    private String issueNumber;

    public Magazine(int id, String title, int year, String issueNumber) {
        super(id, title, year);
        setIssueNumber(issueNumber);
    }

    public String getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(String issueNumber) {
        if (issueNumber == null || issueNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue number cannot be empty.");
        }
        this.issueNumber = issueNumber.trim();
    }

    @Override
    public String getDetails() {
        return "Magazine Details\n"
                + "ID: " + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Year: " + getYear() + "\n"
                + "Issue Number: " + issueNumber;
    }
}