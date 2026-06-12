package br.com.zenon.fraud;

import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {
    private static final String DEFAULT_PAYSIM_FILE = "D:\\modulo1-projeto-zenon-bank\\data\\PS_20174392719_1491204439457_log.csv";

    public static void main(String[] args) throws Exception {
        String paysimFile = resolvePaySimFile(args);
        Locale locale = resolveLocale(args);
        ResourceBundle bundle = ResourceBundle.getBundle("report", locale);
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(locale);

        TransactionReport report = new TransactionReport();
        TransactionReport.TransactionReportResult result = report.processarArquivo(paysimFile);

        System.out.println(bundle.getString("total.lines") + ": " + result.totalLinhas());
        System.out.println(bundle.getString("total.frauds") + ": " + result.totalFraudes());
        System.out.println(bundle.getString("total.value") + ": " + currencyFormat.format(result.valorTotalTransacionado()));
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

    private static Locale resolveLocale(String[] args) {
        if (args.length > 1 && "en".equalsIgnoreCase(args[1])) {
            return Locale.ENGLISH;
        }

        return Locale.of("pt", "BR");
    }
}
