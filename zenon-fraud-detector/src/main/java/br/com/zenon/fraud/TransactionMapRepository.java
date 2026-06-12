package br.com.zenon.fraud;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TransactionMapRepository implements TransactionRepository {
    private final Map<String, Transaction> transactionsByOriginName;

    public TransactionMapRepository(List<Transaction> transactions) {
        this.transactionsByOriginName = new HashMap<>();
        transactions.forEach(transaction -> transactionsByOriginName.putIfAbsent(transaction.nomeOrig(), transaction));
    }

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        return Optional.ofNullable(transactionsByOriginName.get(originName));
    }

    @Override
    public void save(Transaction transaction) {
        transactionsByOriginName.putIfAbsent(transaction.nomeOrig(), transaction);
    }
}
