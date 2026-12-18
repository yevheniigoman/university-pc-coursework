package ua.iasa.searchsystem.core;

import java.util.List;
import java.util.LinkedList;

public interface InvertedIndex {
    void put(String term, int docId);
    List<Integer> get(String term);
    int size();

    interface Entry {
        String term();
        LinkedList<Integer> postings();
    }
}
