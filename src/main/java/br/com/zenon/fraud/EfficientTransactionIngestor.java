package br.com.zenon.fraud;

import br.com.zenon.exceptions.ErrorDetail;
import br.com.zenon.exceptions.TransactionIngestorConstraintsException;
import br.com.zenon.fraud.factories.TransactionFactory;
import br.com.zenon.validations.TransacionIngestorValidator;
import br.com.zenon.validations.handlers.NotificationHandler;
import br.com.zenon.validations.handlers.ValidationHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    private static final Logger logger = Logger.getLogger(EfficientTransactionIngestor.class.getName());

    private static final String DEFAULT_DELIMITER = ",";
    private static final int DEFAULT_TRANSACTION_LIMIT = 1_000;

    private EfficientTransactionIngestor() {}


    public static void create(
            final ValidationHandler validationHandler,
            final String fileName,
            final String delimiter,
            final Boolean skipHeader,
            final Integer limit,
            final Consumer<List<Transaction>> transactionConsumer
    ) {
        validate(validationHandler, fileName, transactionConsumer);

        Path filePath = Path.of(fileName);

        try (Stream<String> fileContents = Files.lines(filePath)) {
            fileContents
                    .skip(Boolean.TRUE.equals(skipHeader) ? 1 : 0)
                    .limit(limit == null ? DEFAULT_TRANSACTION_LIMIT : limit)
                    .map(line -> line.trim().split(delimiter))
                    .filter(fields -> fields.length == 11)
                    .map(fields -> EfficientTransactionIngestor.parseTransaction(validationHandler, fields))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .forEach(transactionConsumer);

        } catch (IOException e) {
            final var error = ErrorDetail.of("fileName", "Erro ao ler arquivo: %s".formatted(fileName), EfficientTransactionIngestor.class);
            logger.log(Level.SEVERE, error.toString(), e);
            throw TransactionIngestorConstraintsException.with(error);
        } catch (Exception e) {
            final var error = ErrorDetail.of("Erro inesperado ao ler arquivo: %s".formatted(fileName), EfficientTransactionIngestor.class);
            logger.log(Level.SEVERE, error.toString(), e);
            throw TransactionIngestorConstraintsException.with(error);
        }
    }

    public static void create(
            final ValidationHandler validationHandler,
            final String fileName,
            final Consumer<Transaction> transactionConsumer
    ) {
        create(validationHandler, fileName, DEFAULT_DELIMITER, Boolean.TRUE, DEFAULT_TRANSACTION_LIMIT, transactionConsumer);
    }

    public static void create(
            final ValidationHandler validationHandler,
            final String fileName,
            final Integer limit,
            final Consumer<Transaction> transactionConsumer
    ) {
        create(validationHandler, fileName, DEFAULT_DELIMITER, Boolean.TRUE, limit, transactionConsumer);
    }

    private static void validate(ValidationHandler validationHandler, String fileName, Consumer<?> transactionConsumer) {
        if (validationHandler == null) {
            throw TransactionIngestorConstraintsException.with(ErrorDetail.of("ValidationHandler cannot be null", EfficientTransactionIngestor.class));
        }
        if (fileName == null || fileName.isBlank()) {
            throw TransactionIngestorConstraintsException.with(ErrorDetail.of("File name cannot be null or blank", EfficientTransactionIngestor.class));
        }
        if (transactionConsumer == null) {
            throw TransactionIngestorConstraintsException.with(ErrorDetail.of("Transaction consumer cannot be null", EfficientTransactionIngestor.class));
        }
    }

    private static Optional<Transaction> parseTransaction(final ValidationHandler validationHandler, final String[] fields) {
        NotificationHandler notifier = NotificationHandler.create();
        validationFields(notifier, fields);

        if (notifier.hasErrors()) {
            validationHandler.append(notifier);
            return Optional.empty();
        }

        final String step = fields[0];
        final String type = fields[1];
        final String amount = fields[2];
        final String nameOrig = fields[3];
        final String oldBalanceOrig = fields[4];
        final String newBalanceOrig = fields[5];
        final String nameDest = fields[6];
        final String oldBalanceDest = fields[7];
        final String newBalanceDest = fields[8];
        final String isFraud = fields[9];
        final String isFlaggedFraud = fields[10];

        return Optional.of(TransactionFactory.create(
                step,
                type,
                amount,
                nameOrig,
                oldBalanceOrig,
                newBalanceOrig,
                nameDest,
                oldBalanceDest,
                newBalanceDest,
                isFraud,
                isFlaggedFraud
        ));
    }

    private static void validationFields(final ValidationHandler validationHandler, final String[] fields) {
        final var validator = TransacionIngestorValidator.of(validationHandler, fields);
        validator.validate();
    }

}
