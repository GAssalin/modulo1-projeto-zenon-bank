package br.com.zenon.fraud;

import java.math.BigDecimal;

public record Transaction(
        Long step,
        TransactionType type,
        BigDecimal amount,
        String nomeOrig,
        BigDecimal oldBalanceOrig,
        BigDecimal newbalanceOrig,
        String nameDest,
        BigDecimal oldBalanceDest,
        BigDecimal newBalanceDest,
        int isFraud,
        int isFlaggedFraud
) { }
