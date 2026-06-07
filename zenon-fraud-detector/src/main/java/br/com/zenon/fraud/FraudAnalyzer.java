package br.com.zenon.fraud;

import java.util.List;

public class FraudAnalyzer {
    private List<Transaction> transacoesValidas;

    public List<Transaction> getTransacoesValidas() {
        return transacoesValidas;
    }

    public void setTransacoesValidas(List<Transaction> transacoesValidas) {
        this.transacoesValidas = transacoesValidas;
    }
}
