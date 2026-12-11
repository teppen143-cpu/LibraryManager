package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Library {
    private final ArrayList<LibraryItem> items;

    public Library() {
        items = new ArrayList<>();
    }

    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Library item cannot be null.");
        }
        if (findById(item.getId()) != null) {
            throw new IllegalArgumentException("An item with this ID already exists.");
        }
        items.add(item);
    }

    public boolean remove(int id) {
        return items.removeIf(item -> item.getId() == id);
    }

    public void update(LibraryItem updatedItem) {
        if (updatedItem == null) {
            throw new IllegalArgumentException("Updated item cannot be null.");
        }

        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == updatedItem.getId()) {
                items.set(i, updatedItem);
                return;
            }
        }

        throw new IllegalArgumentException("Item was not found.");
    }

    public List<LibraryItem> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public List<LibraryItem> search(String keyword) {
        ArrayList<LibraryItem> results = new ArrayList<>();
        String query = keyword == null ? "" : keyword.trim().toLowerCase();

        if (query.isEmpty()) {
            results.addAll(items);
            return results;
        }

        for (LibraryItem item : items) {
            boolean titleMatches = item.getTitle().toLowerCase().contains(query);
            boolean authorMatches = item instanceof Book
                    && ((Book) item).getAuthor().toLowerCase().contains(query);

            if (titleMatches || authorMatches) {
                results.add(item);
            }
        }

        return results;
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public int nextId() {
        int highestId = 0;
        for (LibraryItem item : items) {
            if (item.getId() > highestId) {
                highestId = item.getId();
            }
        }
        return highestId + 1;
    }
}
