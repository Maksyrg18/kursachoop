package com.socialmedia.utils;

import com.socialmedia.model.Searchable;
import java.util.List;
import java.util.stream.Collectors;

public class SearchEngine {

    public static <T extends Searchable> List<T> search(List<T> items, String query) {
        if (query == null || query.trim().isEmpty()) {
            return items;
        }

        return items.stream()
                .filter(item -> item.matchesSearch(query))
                .collect(Collectors.toList());
    }

    public static <T extends Searchable> String getSearchPreview(T item, String query) {
        String content = item.getSearchableContent();
        int index = content.toLowerCase().indexOf(query.toLowerCase());

        if (index >= 0) {
            int start = Math.max(0, index - 20);
            int end = Math.min(content.length(), index + query.length() + 20);
            return "..." + content.substring(start, end) + "...";
        }

        return content.substring(0, Math.min(50, content.length())) + "...";
    }
}