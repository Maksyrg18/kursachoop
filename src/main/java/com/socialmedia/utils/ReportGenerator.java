package com.socialmedia.utils;

import com.socialmedia.model.Reportable;
import java.util.List;

public class ReportGenerator {

    public static String generateCombinedReport(List<? extends Reportable> items) {
        StringBuilder report = new StringBuilder();
        report.append("=== ОТЧЕТ ===\n");
        report.append("Всего элементов: ").append(items.size()).append("\n\n");

        for (Reportable item : items) {
            report.append(item.generateReport()).append("\n---\n");
        }

        return report.toString();
    }

    public static void printStatistics(List<? extends Reportable> items) {
        System.out.println("Статистика по " + items.size() + " элементам:");
        for (Reportable item : items) {
            System.out.println(item.getStatistics());
        }
    }
}