package com.socialmedia.model;

import java.util.Map;

public interface Reportable {
    String generateReport();
    Map<String, Object> getStatistics();
}