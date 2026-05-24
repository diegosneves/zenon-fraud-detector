package br.com.zenon.repositories;

import br.com.zenon.configs.MySQLDatabaseFactory;
import br.com.zenon.enums.TransactionType;
import br.com.zenon.exceptions.DatabaseConstraintsException;
import br.com.zenon.exceptions.ErrorDetail;
import br.com.zenon.fraud.Transaction;
import br.com.zenon.model.TransactionEntity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionMySQLRepository implements TransactionRepository {

    private static final String FIND_ALL_SQL = "SELECT * FROM transactions";
    private static final String INSERT_SQL = "INSERT INTO transactions (step, type, amount, origin_name, origin_old_balance, origin_new_balance, recipient_name, recipient_old_balance, recipient_new_balance, is_fraud, is_flagged_fraud) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String FIND_TRANSACTIONS_BY_ORIGIN_NAME_SQL = "SELECT * FROM transactions WHERE origin_name = ?";

    private Connection getConnection() {
        return MySQLDatabaseFactory.getInstance().getConnection();
    }

    @Override
    public void save(final Transaction transaction) {
        try (PreparedStatement query = this.getConnection().prepareStatement(INSERT_SQL)) {
            query.setInt(1, transaction.step());
            query.setString(2, transaction.type().name());
            query.setBigDecimal(3, transaction.amount());

            query.setString(4, transaction.origin().name());
            query.setBigDecimal(5, transaction.origin().oldBalance());
            query.setBigDecimal(6, transaction.origin().newBalance());

            query.setString(7, transaction.recipient().name());
            query.setBigDecimal(8, transaction.recipient().oldBalance());
            query.setBigDecimal(9, transaction.recipient().newBalance());

            query.setBoolean(10, transaction.isFraud());
            query.setBoolean(11, transaction.isFlaggedFraud());
            query.executeUpdate();

        } catch (Exception e) {
            throw DatabaseConstraintsException.with(ErrorDetail.of("save", e.getMessage(), this.getClass()));
        }
    }

    @Override
    public Optional<Transaction> findByNameOrig(final String nameOrig) {
        try (PreparedStatement query = this.getConnection().prepareStatement(FIND_TRANSACTIONS_BY_ORIGIN_NAME_SQL)) {
            Optional<Transaction> result = Optional.empty();
            query.setString(1, nameOrig);
            try (ResultSet resultSet = query.executeQuery()) {
                final var entity = new TransactionEntity();
                if (resultSet.next()) {
                    populateTransactionEntity(entity, resultSet);
                    result = Optional.of(entity.toTransaction());
                }
                return result;
            }
        } catch (Exception e) {
            throw DatabaseConstraintsException.with(ErrorDetail.of("findByNameOrig", e.getMessage(), this.getClass()));
        }
    }

    private static void populateTransactionEntity(TransactionEntity entity, ResultSet resultSet) throws SQLException {
        entity.setId(resultSet.getLong("id"));
        entity.setStep(resultSet.getInt("step"));
        entity.setType(TransactionType.valueOf(resultSet.getString("type")));
        entity.setAmount(resultSet.getBigDecimal("amount"));

        entity.setOriginName(resultSet.getString("origin_name"));
        entity.setOriginOldBalance(resultSet.getBigDecimal("origin_old_balance"));
        entity.setOriginNewBalance(resultSet.getBigDecimal("origin_new_balance"));

        entity.setRecipientName(resultSet.getString("recipient_name"));
        entity.setRecipientOldBalance(resultSet.getBigDecimal("recipient_old_balance"));
        entity.setRecipientNewBalance(resultSet.getBigDecimal("recipient_new_balance"));

        entity.setFraud(resultSet.getBoolean("is_fraud"));
        entity.setFlaggedFraud(resultSet.getBoolean("is_flagged_fraud"));
    }

    @Override
    public List<Transaction> findAll() {
        List<Transaction> transactions = new ArrayList<>();
        try (PreparedStatement query = this.getConnection().prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = query.executeQuery()
        ) {
            while (resultSet.next()) {
                final var entity = new TransactionEntity();
                populateTransactionEntity(entity, resultSet);
                transactions.add(entity.toTransaction());
            }

        } catch (Exception e) {
            throw DatabaseConstraintsException.with(ErrorDetail.of("find-all-transactions", e.getMessage(), this.getClass()));
        }
        return transactions;
    }

    @Override
    public Optional<Transaction> findLast() {
        return Optional.empty();
    }

    @Override
    public Optional<Transaction> findFirst() {
        return Optional.empty();
    }
}
