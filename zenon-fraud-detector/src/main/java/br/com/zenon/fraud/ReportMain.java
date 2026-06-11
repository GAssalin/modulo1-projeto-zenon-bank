package br.com.zenon.fraud;

import java.nio.file.Files;
import java.nio.file.Path;

public class ReportMain {
    private static final String DEFAULT_PAYSIM_FILE = "D:\\modulo1-projeto-zenon-bank\\data\\PS_20174392719_1491204439457_log.csv";

    public static void main(String[] args) throws Exception {
        String paysimFile = resolvePaySimFile(args);

        TransactionReport report = new TransactionReport();
        TransactionReport.TransactionReportResult result = report.processarArquivo(paysimFile);

        System.out.println("Total de linhas: " + result.totalLinhas());
        System.out.println("Total de fraudes: " + result.totalFraudes());
        System.out.println("Valor total transacionado: " + result.valorTotalTransacionado());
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
