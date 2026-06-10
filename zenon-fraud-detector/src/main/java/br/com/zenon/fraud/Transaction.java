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
) {
    public Transaction {
        if (step == null || type == null || amount == null || nomeOrig == null ||
                oldBalanceOrig == null || newbalanceOrig == null || nameDest == null ||
                oldBalanceDest == null || newBalanceDest == null) {
            throw new IllegalArgumentException("Nenhum campo pode ser nulo");
        }

        if (step < 1) {
            throw new IllegalArgumentException("Step deve ser maior ou igual a 1");
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0 ||
                oldBalanceOrig.compareTo(BigDecimal.ZERO) < 0 ||
                newbalanceOrig.compareTo(BigDecimal.ZERO) < 0 ||
                oldBalanceDest.compareTo(BigDecimal.ZERO) < 0 ||
                newBalanceDest.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valores monetários não podem ser negativos");
        }
    }

    @Override
    public String toString() {
        return "Transaction[step=" + step +
                ", type=" + type +
                ", amount=" + amount +
                ", origin=TransactionCustomer[name=" + nomeOrig +
                ", oldBalance=" + oldBalanceOrig +
                ", newBalance=" + newbalanceOrig +
                "], recipient=TransactionCustomer[name=" + nameDest +
                ", oldBalance=" + oldBalanceDest +
                ", newBalance=" + newBalanceDest +
                "], isFraud=" + (isFraud == 1) +
                ", isFlaggedFraud=" + (isFlaggedFraud == 1) +
                "]";
    }
}
