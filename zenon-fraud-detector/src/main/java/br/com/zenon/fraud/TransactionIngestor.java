package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TransactionIngestor {
    private static final int DEFAULT_TRANSACTION_LIMIT = 100_000;

    List<Transaction> getErrorsFromCSVFile(String endereco) throws Exception {
        List<Transaction> lista = new ArrayList<>();

        Path path = Path.of(endereco);
        try (var lines = Files.lines(path)) {
            lines.skip(1)
                    .forEach(line -> {
                        try {
                            lista.add(parseTransaction(line));
                        } catch (Exception e) {
                            System.err.println("Erro: " + line + " - " + e.getMessage());
                        }
                    });
        }

        return lista;
    }

    List<Transaction> getFirst1000LinesFromCSVFile(String endereco) throws Exception {
        return getTransactionsFromCSVFile(endereco, 1000);
    }

    public List<Transaction> getFirst100000LinesFromCSVFile(String endereco) throws Exception {
        return getTransactionsFromCSVFile(endereco, DEFAULT_TRANSACTION_LIMIT);
    }

    public List<Transaction> getTransactionsFromCSVFile(String endereco) throws Exception {
        return getTransactionsFromCSVFile(endereco, DEFAULT_TRANSACTION_LIMIT);
    }

    public List<Transaction> getTransactionsFromCSVFile(String endereco, int limit) throws Exception {
        List<Transaction> lista = new ArrayList<>();

        Path path = Path.of(endereco);
        try (var lines = Files.lines(path)) {
            lines.skip(1)
                    .limit(limit)
                    .map(this::parseTransaction)
                    .forEach(lista::add);
        }

        return lista;
    }

    public FraudAnalyzer findAmountByFraudTrue(String endereco) throws Exception {
        FraudAnalyzer analyzer = new FraudAnalyzer();

        List<Transaction> lista = new ArrayList<>();
        Path path = Path.of(endereco);
        try (var lines = Files.lines(path)) {
            lines.skip(1)
                    .map(this::parseTransaction)
                    .filter(transaction -> transaction.isFraud() == 1)
                    .forEach(lista::add);
        }
        analyzer.setTransacoesValidas(lista);
        return analyzer;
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
}
