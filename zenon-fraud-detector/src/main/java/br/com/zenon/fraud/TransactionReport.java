package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public class TransactionReport {

    public TransactionReportResult processarArquivo(String endereco) throws Exception {
        Path path = Path.of(endereco);

        try (var lines = Files.lines(path)) {
            return lines.skip(1)
                    .map(this::parseReportLine)
                    .reduce(
                            new TransactionReportResult(0, 0, BigDecimal.ZERO),
                            TransactionReportResult::add,
                            TransactionReportResult::combine
                    );
        }
    }

    private TransactionReportResult parseReportLine(String line) {
        String[] columns = line.split(",");

        int isFraud = Integer.parseInt(columns[9]);
        BigDecimal amount = new BigDecimal(columns[2]);

        return new TransactionReportResult(
                1,
                isFraud == 1 ? 1 : 0,
                amount
        );
    }

    public record TransactionReportResult(
            long totalLinhas,
            long totalFraudes,
            BigDecimal valorTotalTransacionado
    ) {
        private TransactionReportResult add(TransactionReportResult other) {
            return new TransactionReportResult(
                    totalLinhas + other.totalLinhas,
                    totalFraudes + other.totalFraudes,
                    valorTotalTransacionado.add(other.valorTotalTransacionado)
            );
        }

        private TransactionReportResult combine(TransactionReportResult other) {
            return add(other);
        }
    }
}
