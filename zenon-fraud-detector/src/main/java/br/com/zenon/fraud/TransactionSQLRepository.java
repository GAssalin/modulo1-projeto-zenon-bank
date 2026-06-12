package br.com.zenon.fraud;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository, AutoCloseable {
    private static final String INSERT_SQL = """
            INSERT INTO TRANSACTIONS (
                STEP, TYPE, AMOUNT, NAME_ORIG, OLD_BALANCE_ORIG, NEW_BALANCE_ORIG,
                NAME_DEST, OLD_BALANCE_DEST, NEW_BALANCE_DEST, IS_FRAUD, IS_FLAGGED_FRAUD
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String DELETE_ALL_SQL = "DELETE FROM TRANSACTIONS";

    private static final String FIND_BY_ORIGIN_SQL = """
            SELECT STEP, TYPE, AMOUNT, NAME_ORIG, OLD_BALANCE_ORIG, NEW_BALANCE_ORIG,
                   NAME_DEST, OLD_BALANCE_DEST, NEW_BALANCE_DEST, IS_FRAUD, IS_FLAGGED_FRAUD
              FROM TRANSACTIONS
             WHERE NAME_ORIG = ?
             LIMIT 1
            """;

    private final Connection connection;

    public TransactionSQLRepository(String url, String user, String password) throws SQLException {
        this.connection = DriverManager.getConnection(url, user, password);
    }

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        try (PreparedStatement statement = connection.prepareStatement(FIND_BY_ORIGIN_SQL)) {
            statement.setString(1, originName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTransaction(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar transação no MySQL", e);
        }
    }

    @Override
    public synchronized void save(Transaction transaction) {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            fillStatement(statement, transaction);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar transação no MySQL", e);
        }
    }

    public synchronized void saveAll(List<Transaction> transactions) {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            connection.setAutoCommit(false);

            for (Transaction transaction : transactions) {
                fillStatement(statement, transaction);
                statement.addBatch();
            }

            statement.executeBatch();
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException("Erro ao salvar lote de transações no MySQL", e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                throw new RuntimeException("Erro ao restaurar auto commit", e);
            }
        }
    }

    public synchronized void deleteAll() {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_ALL_SQL)) {
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao limpar tabela TRANSACTIONS", e);
        }
    }

    private void fillStatement(PreparedStatement statement, Transaction transaction) throws SQLException {
        statement.setLong(1, transaction.step());
        statement.setString(2, transaction.type().name());
        statement.setBigDecimal(3, transaction.amount());
        statement.setString(4, transaction.nomeOrig());
        statement.setBigDecimal(5, transaction.oldBalanceOrig());
        statement.setBigDecimal(6, transaction.newbalanceOrig());
        statement.setString(7, transaction.nameDest());
        statement.setBigDecimal(8, transaction.oldBalanceDest());
        statement.setBigDecimal(9, transaction.newBalanceDest());
        statement.setInt(10, transaction.isFraud());
        statement.setInt(11, transaction.isFlaggedFraud());
    }

    private Transaction mapTransaction(ResultSet resultSet) throws SQLException {
        return new Transaction(
                resultSet.getLong("STEP"),
                TransactionType.valueOf(resultSet.getString("TYPE")),
                resultSet.getBigDecimal("AMOUNT"),
                resultSet.getString("NAME_ORIG"),
                resultSet.getBigDecimal("OLD_BALANCE_ORIG"),
                resultSet.getBigDecimal("NEW_BALANCE_ORIG"),
                resultSet.getString("NAME_DEST"),
                resultSet.getBigDecimal("OLD_BALANCE_DEST"),
                resultSet.getBigDecimal("NEW_BALANCE_DEST"),
                resultSet.getInt("IS_FRAUD"),
                resultSet.getInt("IS_FLAGGED_FRAUD")
        );
    }

    private void rollback() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao executar rollback", e);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
