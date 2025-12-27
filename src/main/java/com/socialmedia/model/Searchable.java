package com.socialmedia.model;

public interface Searchable {
    boolean matchesSearch(String query);
    String getSearchableContent();
}