package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class MainClass {
    private static final String DEFAULT_PAYSIM_FILE = "D:\\modulo1-projeto-zenon-bank\\data\\PS_20174392719_1491204439457_log.csv";
    private static final String EXISTING_ORIGIN_CLIENT = "C1231006815";
    private static final String NON_EXISTING_ORIGIN_CLIENT = "C12345";
    private static final String WORST_CASE_ORIGIN_CLIENT = "C1868032458";

    public static void main(String[] args) throws Exception {
        executarExercicio6(args);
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
        List<Transaction> lista = ingestor.getFirst1000LinesFromCSVFile(DEFAULT_PAYSIM_FILE);
        lista.forEach(System.out::println);
    }

    private static void executarExercicio4() throws Exception {
        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> lista = ingestor.getErrorsFromCSVFile("D:\\modulo1-projeto-zenon-bank\\data\\paysim_with_bad_data.csv");
        lista.forEach(System.out::println);
    }

    private static void executarExercicio5() throws Exception {
        TransactionIngestor ingestor = new TransactionIngestor();
        FraudAnalyzer analyzer = ingestor.findAmountByFraudTrue(DEFAULT_PAYSIM_FILE);

        System.out.println("1. Total de Fraudes: " + analyzer.getTransacoesValidas().size());

        System.out.println("2. Top 3 Fraudes de Maior Valor: ");
        analyzer.getTransacoesValidas().stream()
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .limit(3)
                .map(Transaction::amount)
                .forEach(System.out::println);

        System.out.println("3. Clientes Suspeitos: ");
        analyzer.getTransacoesValidas().stream()
                .map(Transaction::nomeOrig)
                .distinct()
                .limit(3)
                .forEach(System.out::println);

        BigDecimal total = analyzer.getTransacoesValidas().stream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("4. Prejuízo Total: " + total);

        System.out.println("5. Fraudes por Tipo: ");
        Map<TransactionType, Long> fraudesPorTipo = analyzer.getTransacoesValidas().stream()
                .collect(Collectors.groupingBy(
                        Transaction::type,
                        Collectors.counting()
                ));

        fraudesPorTipo.forEach((tipo, quantidade) ->
                System.out.println("- " + tipo + ": " + quantidade)
        );
    }

    private static void executarExercicio6(String[] args) throws Exception {
        String paysimFile = resolvePaySimFile(args);

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.getFirst100000LinesFromCSVFile(paysimFile);

        System.out.println("Total de transações carregadas: " + transactions.size());

        TransactionRepository listRepository = new TransactionListRepository(transactions);
        printSearchResult(listRepository, NON_EXISTING_ORIGIN_CLIENT);
        printSearchResult(listRepository, EXISTING_ORIGIN_CLIENT);

        long listStart = System.nanoTime();
        Optional<Transaction> transactionFromList = listRepository.findByNameOrig(WORST_CASE_ORIGIN_CLIENT);
        long listEnd = System.nanoTime();
        printBenchmarkResult("List", WORST_CASE_ORIGIN_CLIENT, transactionFromList, listEnd - listStart);

        TransactionRepository mapRepository = new TransactionMapRepository(transactions);
        long mapStart = System.nanoTime();
        Optional<Transaction> transactionFromMap = mapRepository.findByNameOrig(WORST_CASE_ORIGIN_CLIENT);
        long mapEnd = System.nanoTime();
        printBenchmarkResult("Map", WORST_CASE_ORIGIN_CLIENT, transactionFromMap, mapEnd - mapStart);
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

    private static void printSearchResult(TransactionRepository repository, String nameOrig) {
        Optional<Transaction> transaction = repository.findByNameOrig(nameOrig);
        transaction.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Transação não encontrada para o cliente " + nameOrig)
        );
    }

    private static void printBenchmarkResult(String repositoryType, String nameOrig, Optional<Transaction> transaction, long elapsedNanos) {
        System.out.println("Busca usando " + repositoryType + " pelo cliente " + nameOrig + ":");
        transaction.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Transação não encontrada para o cliente " + nameOrig)
        );
        System.out.println("Tempo de busca usando " + repositoryType + ": " + elapsedNanos + " ns");
    }
}
