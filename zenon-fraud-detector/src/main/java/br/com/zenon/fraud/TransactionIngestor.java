package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionIngestor {

    List<Transaction> getFirst1000LinesFromCSVFile(String endereco) throws Exception {
        List<Transaction> lista = new ArrayList<>();

        Path path = Path.of(endereco);
        try (var lines = Files.lines(path)) {
            lines.skip(1) //Cabeçalho ignorado
                    .limit(1000)
                    .map(line -> line.split(","))
                    .forEach(columns -> {
                        lista.add(new Transaction(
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
                                Integer.parseInt(columns[10])));
                    });
        }

        return lista;
    }

}
