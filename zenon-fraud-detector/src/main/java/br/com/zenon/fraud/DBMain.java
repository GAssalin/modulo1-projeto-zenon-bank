package br.com.zenon.fraud;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class DBMain {
    private static final String DEFAULT_PAYSIM_FILE = "D:\\modulo1-projeto-zenon-bank\\data\\PS_20174392719_1491204439457_log.csv";
    private static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/zenon_bank?rewriteBatchedStatements=true";
    private static final String DEFAULT_DB_USER = "zenon";
    private static final String DEFAULT_DB_PASSWORD = "zenon";
    private static final int TRANSACTION_LIMIT = 10_000;

    public static void main(String[] args) throws Exception {
        String paysimFile = resolvePaySimFile(args);
        String dbUrl = args.length > 1 ? args[1] : DEFAULT_DB_URL;
        String dbUser = args.length > 2 ? args[2] : DEFAULT_DB_USER;
        String dbPassword = args.length > 3 ? args[3] : DEFAULT_DB_PASSWORD;

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.getTransactionsFromCSVFile(paysimFile, TRANSACTION_LIMIT);

        try (TransactionSQLRepository repository = new TransactionSQLRepository(dbUrl, dbUser, dbPassword)) {
            long start = System.currentTimeMillis();
            repository.saveAll(transactions);
            long end = System.currentTimeMillis();

            System.out.println("Total de transações inseridas: " + transactions.size());
            System.out.println("Tempo de inserção em lote: " + (end - start) + " ms");

            printSearchResult(repository, "C1231006815");
            printSearchResult(repository, "C12345");
        }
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

    private static void printSearchResult(TransactionRepository repository, String originName) {
        Optional<Transaction> transaction = repository.findByOriginName(originName);
        transaction.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Transação não encontrada para o cliente " + originName)
        );
    }
}
