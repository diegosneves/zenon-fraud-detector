package br.com.zenon.model;

import br.com.zenon.enums.TransactionType;
import br.com.zenon.fraud.Transaction;
import br.com.zenon.fraud.TransactionCustomer;

import java.math.BigDecimal;

public class TransactionEntity {

    private Long id;
    private Integer step;
    private TransactionType type;
    private BigDecimal amount;

    private String originName;
    private BigDecimal originOldBalance;
    private BigDecimal originNewBalance;

    private String recipientName;
    private BigDecimal recipientOldBalance;
    private BigDecimal recipientNewBalance;

    private Boolean isFraud;
    private Boolean isFlaggedFraud;

    public TransactionEntity() {
    }

    public static TransactionEntity from(final Transaction transaction) {
        final var entity = new TransactionEntity();
        entity.step = transaction.step();
        entity.type = transaction.type();
        entity.amount = transaction.amount();

        entity.originName = transaction.origin().name();
        entity.originOldBalance = transaction.origin().oldBalance();
        entity.originNewBalance = transaction.origin().newBalance();

        entity.recipientName = transaction.recipient().name();
        entity.recipientOldBalance = transaction.recipient().oldBalance();
        entity.recipientNewBalance = transaction.recipient().newBalance();

        entity.isFraud = transaction.isFraud();
        entity.isFlaggedFraud = transaction.isFlaggedFraud();
        return entity;
    }

    public Transaction toTransaction() {
        final var origin = TransactionCustomer.of(
                this.originName,
                this.originOldBalance,
                this.originNewBalance
        );

        final var recipient = TransactionCustomer.of(
                this.recipientName,
                this.recipientOldBalance,
                this.recipientNewBalance
        );

        return Transaction.create(
                this.step,
                this.type,
                this.amount,
                origin,
                recipient,
                this.isFraud,
                this.isFlaggedFraud
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStep() {
        return step;
    }

    public void setStep(Integer step) {
        this.step = step;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getOriginName() {
        return originName;
    }

    public void setOriginName(String originName) {
        this.originName = originName;
    }

    public BigDecimal getOriginOldBalance() {
        return originOldBalance;
    }

    public void setOriginOldBalance(BigDecimal originOldBalance) {
        this.originOldBalance = originOldBalance;
    }

    public BigDecimal getOriginNewBalance() {
        return originNewBalance;
    }

    public void setOriginNewBalance(BigDecimal originNewBalance) {
        this.originNewBalance = originNewBalance;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public BigDecimal getRecipientOldBalance() {
        return recipientOldBalance;
    }

    public void setRecipientOldBalance(BigDecimal recipientOldBalance) {
        this.recipientOldBalance = recipientOldBalance;
    }

    public BigDecimal getRecipientNewBalance() {
        return recipientNewBalance;
    }

    public void setRecipientNewBalance(BigDecimal recipientNewBalance) {
        this.recipientNewBalance = recipientNewBalance;
    }

    public Boolean getFraud() {
        return isFraud;
    }

    public void setFraud(Boolean fraud) {
        isFraud = fraud;
    }

    public Boolean getFlaggedFraud() {
        return isFlaggedFraud;
    }

    public void setFlaggedFraud(Boolean flaggedFraud) {
        isFlaggedFraud = flaggedFraud;
    }
}
