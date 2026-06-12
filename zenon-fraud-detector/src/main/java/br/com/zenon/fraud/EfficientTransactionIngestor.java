package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor implements AutoCloseable {
    private static final int DEFAULT_TRANSACTION_LIMIT = 10_000;
    private static final int DEFAULT_BATCH_SIZE = 10_000;

    private final ExecutorService executorService;

    public EfficientTransactionIngestor() {
        this(Runtime.getRuntime().availableProcessors());
    }

    public EfficientTransactionIngestor(int numberOfThreads) {
        this.executorService = Executors.newFixedThreadPool(numberOfThreads);
    }

    public void readAsStream(String fileName, Consumer<Transaction> consumer) throws Exception {
        readAsStream(fileName, DEFAULT_TRANSACTION_LIMIT, consumer);
    }

    public void readAsStream(String fileName, int limit, Consumer<Transaction> consumer) throws Exception {
        Path path = Path.of(fileName);

        try (Stream<String> lines = Files.lines(path)) {
            lines.skip(1)
                    .limit(limit)
                    .forEach(line -> processLine(line, consumer));
        }
    }

    public void readBatch(String fileName, Consumer<List<Transaction>> consumer) throws Exception {
        readBatch(fileName, DEFAULT_TRANSACTION_LIMIT, DEFAULT_BATCH_SIZE, consumer);
    }

    public void readBatch(String fileName, int limit, Consumer<List<Transaction>> consumer) throws Exception {
        readBatch(fileName, limit, DEFAULT_BATCH_SIZE, consumer);
    }

    public void readBatch(String fileName, int limit, int batchSize, Consumer<List<Transaction>> consumer) throws Exception {
        Path path = Path.of(fileName);
        List<Future<?>> futures = new ArrayList<>();
        List<Transaction> batch = new ArrayList<>(batchSize);

        try (Stream<String> lines = Files.lines(path)) {
            var iterator = lines.skip(1).limit(limit).iterator();

            while (iterator.hasNext()) {
                String line = iterator.next();

                try {
                    batch.add(parseTransaction(line));
                } catch (Exception e) {
                    System.err.println("Erro: " + line + " - " + e.getMessage());
                }

                if (batch.size() == batchSize) {
                    submitBatch(consumer, futures, batch);
                    batch = new ArrayList<>(batchSize);
                }
            }
        }

        if (!batch.isEmpty()) {
            submitBatch(consumer, futures, batch);
        }

        waitForBatches(futures);
    }

    private void processLine(String line, Consumer<Transaction> consumer) {
        try {
            consumer.accept(parseTransaction(line));
        } catch (Exception e) {
            System.err.println("Erro: " + line + " - " + e.getMessage());
        }
    }

    private void submitBatch(Consumer<List<Transaction>> consumer, List<Future<?>> futures, List<Transaction> batch) {
        List<Transaction> batchToProcess = List.copyOf(batch);
        futures.add(executorService.submit(() -> consumer.accept(batchToProcess)));
    }

    private void waitForBatches(List<Future<?>> futures) throws Exception {
        for (Future<?> future : futures) {
            future.get();
        }
    }

    private Transaction parseTransaction(String line) {
        String[] columns = line.split(",");
        return new Transaction(
                Long.parseLong(columns[0]),
                TransactionType.valueOf(columns[1]),
                new BigDecimal(columns[2]),
                columns[3],
                new BigDecimal(columns[4]),
                new BigDecimal(columns[5]),
                columns[6],
                new BigDecimal(columns[7]),
                new BigDecimal(columns[8]),
                Integer.parseInt(columns[9]),
                Integer.parseInt(columns[10])
        );
    }

    @Override
    public void close() {
        executorService.shutdown();
    }
}
