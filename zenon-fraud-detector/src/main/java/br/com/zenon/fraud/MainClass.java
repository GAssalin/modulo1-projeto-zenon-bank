package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.List;

public class MainClass {
    public static void main(String[] args) throws Exception {
        executarExercicio4();
    }

    private static void executarExercicio2() {
        Transaction t1 = new Transaction(
                1L,
                TransactionType.PAYMENT,
                new BigDecimal("9839.64"),
                "C1231006815",
                new BigDecimal("170136.0"),
                new BigDecimal("160296.36"),
                "M1979787155",
                new BigDecimal("0.0"),
                new BigDecimal("0.0"),
                0,
                0
        );

        Transaction t2 = new Transaction(
                743L,
                TransactionType.CASH_OUT,
                new BigDecimal("850002.52"),
                "C1280323807",
                new BigDecimal("850002.52"),
                new BigDecimal("0.0"),
                "C873221189",
                new BigDecimal("6510099.11"),
                new BigDecimal("7360101.63"),
                1,
                0
        );

        System.out.println(t1 + "\n" + t2);
    }

    private static void executarExercicio3() throws Exception {
        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> lista = ingestor.getFirst1000LinesFromCSVFile("D:\\modulo1-projeto-zenon-bank\\data\\PS_20174392719_1491204439457_log.csv");
        lista.forEach(System.out::println);
    }

    private static void executarExercicio4() throws Exception {
        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> lista = ingestor.converteCSVFileToList("D:\\modulo1-projeto-zenon-bank\\data\\paysim_with_bad_data.csv");
        lista.forEach(System.out::println);
    }
}
