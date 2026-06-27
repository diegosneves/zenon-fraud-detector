package br.com.zenon;

import br.com.zenon.configs.MySQLDatabaseFactory;
import br.com.zenon.enums.LocaleType;
import br.com.zenon.exceptions.DatabaseConstraintsException;
import br.com.zenon.fraud.EfficientTransactionIngestor;
import br.com.zenon.fraud.TransactionIngestor;
import br.com.zenon.repositories.TransactionMySQLRepository;
import br.com.zenon.repositories.TransactionRepository;
import br.com.zenon.validations.handlers.NotificationHandler;
import br.com.zenon.validations.handlers.ValidationHandler;

import java.sql.Connection;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class DBMain {

    void main(String[] args) {

        final String locale = args.length > 0 ? args[0] : "PT_BR";
        final LocaleType localeType = LocaleType.valueOf(locale.toUpperCase());

        final var displayLimit = 1;
        final var listSize = 10_000;
        final var fileMap = Map.of(
                1, "data/PS_20174392719_1491204439457_log.csv",
                2, "data/wrong_file.csv"
        );
        ValidationHandler notificationProcessor = NotificationHandler.create();

        try (Connection connection = MySQLDatabaseFactory.getInstance().getConnection()){
            TransactionRepository repository = new TransactionMySQLRepository(connection);
            String nameOrig = "C1231006815";
            Long ini, fim;
            ini = System.nanoTime();

            EfficientTransactionIngestor.create(notificationProcessor, fileMap.get(1), listSize, repository::save);
//            repository.saveAll(ingestor.getTransactions());
//            ingestor.getTransactions()
//                .forEach(repository::save);

            repository.findByNameOrig(nameOrig).ifPresentOrElse(
                    IO::println,
                    () -> IO.println("Transacao nao encontrada para o cliente: %s".formatted(nameOrig))
            );

            fim = System.nanoTime();
            IO.println();
            IO.println("Tempo de execução: " + TimeUnit.NANOSECONDS.toMillis(fim - ini) + " ms");
            IO.println("Tempo de execução: " + (fim - ini) / 1_000_000.0 + " ms");
            IO.println("Tempo de execução: " + (fim - ini) / 1_000_000_000.0 + " seg");
            IO.println("Tempo de execução: " + (fim - ini) / 1_000_000_000_000.0 + " min");


        } catch (DatabaseConstraintsException e) {
            if (notificationProcessor.hasErrors()) {
                IO.println("[ERRO] Erros de validação encontrados durante a execução:");
                notificationProcessor.getErrors().forEach(IO::println);
            }
            IO.println("[ERRO] Falha durante a execução: " + e.getMessage());
            e.getErrors().forEach(IO::println);
            e.printStackTrace();
        } catch (Exception e) {
            IO.println("[ERRO] Falha inesperada durante a execução: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
