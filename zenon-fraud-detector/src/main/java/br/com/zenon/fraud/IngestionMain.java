package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class IngestionMain {
    private static final String DEFAULT_PAYSIM_FILE = "D:\\modulo1-projeto-zenon-bank\\data\\PS_20174392719_1491204439457_log.csv";
    private static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/zenon_bank?rewriteBatchedStatements=true";
    private static final String DEFAULT_DB_USER = "zenon";
    private static final String DEFAULT_DB_PASSWORD = "zenon";
    private static final int DEFAULT_TRANSACTION_LIMIT = 10_000;
    private static final int DEFAULT_BATCH_SIZE = 10_000;

    public static void main(String[] args) throws Exception {
        String paysimFile = resolvePaySimFile(args);
        String dbUrl = args.length > 1 ? args[1] : DEFAULT_DB_URL;
        String dbUser = args.length > 2 ? args[2] : DEFAULT_DB_USER;
        String dbPassword = args.length > 3 ? args[3] : DEFAULT_DB_PASSWORD;
        int transactionLimit = args.length > 4 ? Integer.parseInt(args[4]) : DEFAULT_TRANSACTION_LIMIT;
        int numberOfThreads = args.length > 5 ? Integer.parseInt(args[5]) : Runtime.getRuntime().availableProcessors();
        int batchSize = args.length > 6 ? Integer.parseInt(args[6]) : DEFAULT_BATCH_SIZE;

        AtomicLong totalTransactions = new AtomicLong();
        AtomicLong totalFrauds = new AtomicLong();
        AtomicReference<BigDecimal> totalAmount = new AtomicReference<>(BigDecimal.ZERO);

        long start = System.currentTimeMillis();

        try (TransactionSQLRepository repository = new TransactionSQLRepository(dbUrl, dbUser, dbPassword)) {
            repository.deleteAll();
        }

        try (EfficientTransactionIngestor ingestor = new EfficientTransactionIngestor(numberOfThreads)) {
            ingestor.readBatch(paysimFile, transactionLimit, batchSize, batch -> {
                try (TransactionSQLRepository repository = new TransactionSQLRepository(dbUrl, dbUser, dbPassword)) {
                    repository.saveAll(batch);
                    updateSummary(batch, totalTransactions, totalFrauds, totalAmount);
                } catch (Exception e) {
                    throw new RuntimeException("Erro ao inserir lote no banco", e);
                }
            });
        }

        long end = System.currentTimeMillis();

        System.out.println("Total de transações inseridas: " + totalTransactions.get());
        System.out.println("Total de fraudes: " + totalFrauds.get());
        System.out.println("Valor total transacionado: " + totalAmount.get());
        System.out.println("Threads usadas: " + numberOfThreads);
        System.out.println("Tamanho do lote: " + batchSize);
        System.out.println("Tempo total de ingestão: " + (end - start) + " ms");
    }

    private static void updateSummary(
            List<Transaction> batch,
            AtomicLong totalTransactions,
            AtomicLong totalFrauds,
            AtomicReference<BigDecimal> totalAmount
    ) {
        long batchFrauds = batch.stream()
                .filter(transaction -> transaction.isFraud() == 1)
                .count();

        BigDecimal batchTotal = batch.stream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalTransactions.addAndGet(batch.size());
        totalFrauds.addAndGet(batchFrauds);
        totalAmount.updateAndGet(current -> current.add(batchTotal));
    }

    private static String resolvePaySimFile(String[] args) {
        if (args.length > 0 && Files.exists(Path.of(args[0]))) {
            return args[0];
        }

        if (Files.exists(Path.of(DEFAULT_PAYSIM_FILE))) {
            return DEFAULT_PAYSIM_FILE;
        }

        throw new IllegalArgumentException("Informe o caminho do arquivo PaySim completo como primeiro argumento da aplicação.");
    }
}
