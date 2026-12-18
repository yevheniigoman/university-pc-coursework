package ua.iasa.searchsystem;

import ua.iasa.searchsystem.dto.*;
import ua.iasa.searchsystem.core.InvertedIndex;
import ua.iasa.searchsystem.core.AdvancedConcurrentInvertedIndex;
import ua.iasa.searchsystem.core.construction.DocumentMetadata;
import ua.iasa.searchsystem.core.construction.DefaultDocumentMetadata;
import ua.iasa.searchsystem.core.construction.InvertedIndexConstructionRoutine;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
public class Controller {
    private final WebSocketHandler webSocketHandler;

    private volatile InvertedIndex index = new AdvancedConcurrentInvertedIndex();
    private volatile Map<Integer, String> documentNames = Map.of();
    private volatile StatsDto stats = new StatsDto(0, 0, 0);
    private AtomicBoolean indexing = new AtomicBoolean(false);

    public Controller(WebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    @GetMapping("/api/health")
    public ResponseEntity<HealthDto> health() {
        var body = new HealthDto("ok", false);
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @PostMapping("/api/index")
    public ResponseEntity<IndexResponseDto> index(@RequestBody IndexRequestDto requestBody) throws IOException {
        if (!indexing.compareAndSet(false, true)) {
            return ResponseEntity.status(HttpStatus.LOCKED).build();
        }

        int numThreads;
        if (requestBody.threads() == null || (numThreads = requestBody.threads()) <= 0) {
            indexing.set(false);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new IndexResponseDto("numThreads must be greater than 0"));
        }

        var executor = Executors.newFixedThreadPool(numThreads);
        var scheduledExecutor = Executors.newSingleThreadScheduledExecutor();

        try {
            var nextIndex = new AdvancedConcurrentInvertedIndex();
            var nextDocumentNames = new HashMap<Integer, String>();

            var queue = new ConcurrentLinkedQueue<DocumentMetadata>();
            int queueSize = 0;
            Path dir = Paths.get("./data/D1GB");
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
                int id = 1;
                for (Path path : stream) {
                    if (Files.isRegularFile(path)) {
                        queueSize++;
                        queue.add(new DefaultDocumentMetadata(id, path.toString()));
                        nextDocumentNames.put(id, path.getFileName().toString());
                        id++;
                    }
                }
            }

            var futures = new ArrayList<CompletableFuture<Void>>();
            var processed = new AtomicInteger(0);

            long start = System.nanoTime();
            for (int i = 0; i < numThreads; i++) {
                var future = CompletableFuture.supplyAsync(() -> {
                    try {
                        var routine = new InvertedIndexConstructionRoutine(queue, nextIndex, processed);
                        return routine.call();
                    } catch (Exception e) {
                        throw new CompletionException(e);
                    }
                }, executor);
                futures.add(future);
            }

            var latestReportedProgress = new AtomicInteger(0);
            int numDocuments = queueSize;
            Runnable progressTask = () -> {
                int percents = (int) ((double) processed.get() / numDocuments * 100);
                webSocketHandler.reportProgress(percents);
                latestReportedProgress.set(percents);
            };
            scheduledExecutor.scheduleAtFixedRate(progressTask, 0, 1, TimeUnit.SECONDS);

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .thenRun(() -> {
                        long buildTime = (System.nanoTime() - start) / 1_000_000;
                        index = nextIndex;
                        documentNames = nextDocumentNames;
                        stats = new StatsDto(numDocuments, buildTime, numThreads);
                        executor.shutdownNow();
                        scheduledExecutor.shutdownNow();
                        if (latestReportedProgress.get() != 100) {
                            webSocketHandler.reportProgress(100);
                        }
                        indexing.set(false);
                    });
        } catch (Exception e) {
            executor.shutdownNow();
            scheduledExecutor.shutdownNow();
            indexing.set(false);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @PostMapping("/api/search")
    public ResponseEntity<SearchResponseDto> search(@RequestBody SearchRequestDto requestBody) {
        String query = requestBody.query();
        if (query == null) {
            var responseBody = new SearchResponseDto("query must be specified", null, null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(responseBody);
        }

        var postings = index.get(query.toLowerCase());

        List<SearchResultDto> results;
        if (postings == null) {
            results = List.of();
        } else {
            results = postings.stream().map(id ->
                    new SearchResultDto(id, documentNames.get(id))).toList();
        }
        var responseBody = new SearchResponseDto(null, results.size(), results);
        return ResponseEntity.status(HttpStatus.OK).body(responseBody);
    }

    @GetMapping("/api/stats")
    public ResponseEntity<StatsDto> stats() {
        return ResponseEntity.status(HttpStatus.OK).body(stats);
    }
}
