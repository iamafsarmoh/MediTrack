package com.airtribe.meditrack.interfaces;

import java.util.List;

public interface Searchable<T> {

    List<T> searchByName(String name);

    default void printSearchResults(List<T> results) {
        if (results == null || results.isEmpty()) {
            System.out.println("No results found.");
            return;
        }
        results.forEach(System.out::println);
    }
}