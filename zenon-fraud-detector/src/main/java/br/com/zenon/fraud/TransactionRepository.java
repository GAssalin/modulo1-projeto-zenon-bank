package br.com.zenon.fraud;

import java.util.Optional;

public interface TransactionRepository {
    Optional<Transaction> findByOriginName(String originName);

    default Optional<Transaction> findByNameOrig(String nameOrig) {
        return findByOriginName(nameOrig);
    }

    void save(Transaction transaction);
}
