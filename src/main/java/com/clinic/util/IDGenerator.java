package com.clinic.util;

import java.util.List;

/**
 * Utility class for generating sequential IDs such as D001, P001, and A001.
 */
public class IDGenerator {

    /**
     * Generates the next ID using a prefix and a list of existing IDs.
     *
     * @param prefix the ID prefix, such as D, P, or A
     * @param existingIds the existing IDs to inspect
     * @return the next generated ID
     */
    public static String getNextId(String prefix, List<String> existingIds) {
        int max = 0;

        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix)) {
                try {
                    int number = Integer.parseInt(id.substring(1));
                    if (number > max) {
                        max = number;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Skipping malformed ID: " + id);
                }
            }
        }

        return prefix + String.format("%03d", max + 1);
    }
}