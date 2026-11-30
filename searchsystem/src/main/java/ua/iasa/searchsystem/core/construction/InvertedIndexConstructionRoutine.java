package ua.iasa.searchsystem.core.construction;

import ua.iasa.searchsystem.core.InvertedIndex;

import java.io.FileReader;
import java.io.BufferedReader;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

public class InvertedIndexConstructionRoutine implements Callable<Void> {
    private final Queue<DocumentMetadata> queue;
    private final InvertedIndex index;
    private final AtomicInteger progress;

    public InvertedIndexConstructionRoutine(Queue<DocumentMetadata> queue, InvertedIndex index, AtomicInteger progress) {
        this.queue = queue;
        this.index = index;
        this.progress = progress;
    }

    @Override
    public Void call() throws Exception {
        DocumentMetadata doc;
        while ((doc = queue.poll()) != null) {
            try (var reader = new WordReader(new BufferedReader(new FileReader(doc.path())))) {
                while (reader.hasNext()) {
                    index.put(reader.read().toLowerCase(), doc.id());
                }
            }
            progress.incrementAndGet();
        }
        return null;
    }
}
