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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionMySQLRepository implements TransactionRepository {

    private static final String FIND_ALL_SQL = "SELECT * FROM transactions";

    @Override
    public void save(final Transaction transaction) {

    }

    @Override
    public Optional<Transaction> findByNameOrig(String nameOrig) {
        return Optional.empty();
    }

    @Override
    public List<Transaction> findAll() {
        List<Transaction> transactions = new ArrayList<>();
        try (Connection connection = MySQLDatabaseFactory.getInstance().getConnection();
             PreparedStatement query = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = query.executeQuery()
        ) {

            while (resultSet.next()) {
                final var entity = new TransactionEntity();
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
