package com.library.model;

import com.library.exception.InvalidInputException;
import com.library.exception.InvalidPaymentException;
import com.library.policy.PatronPolicy;
import com.library.util.InputValidator;

import java.math.BigDecimal;

/**
 * Kütüphane üyesi.
 *
 * Ödünç limiti ve günlük ceza üye tipine göre değişir. Bu kurallar Patron'un içine
 * yazılmadı; constructor'dan gelen PatronPolicy nesnesine devredildi (Strategy pattern).
 * Patron sadece kendi ceza bakiyesini tutar.
 */
public class Patron {

    private final String id;
    private final String name;
    private final PatronPolicy policy;
    private BigDecimal fineBalance;

    public Patron(String id, String name, PatronPolicy policy) {
        this.id = InputValidator.requireText(id, "Patron id");
        this.name = InputValidator.requireText(name, "Patron name");
        this.policy = InputValidator.requireNotNull(policy, "Patron policy");
        this.fineBalance = new BigDecimal("0.00");
    }

    /**
     * @return üye tipine göre aynı anda ödünç alınabilecek en fazla materyal sayısı
     */
    public int getBorrowLimit() {
        return policy.getBorrowLimit();
    }

    /**
     * @return üye tipine göre geciken her gün için ceza tutarı
     */
    public BigDecimal getDailyFine() {
        return policy.getDailyFine();
    }

    /**
     * @return üyenin ödenmemiş cezası varsa true
     */
    public boolean hasUnpaidFine() {
        return fineBalance.signum() > 0;
    }

    /**
     * Üyenin ceza bakiyesine tutar ekler. Sıfır ceza kabul edilir (gecikme yoksa).
     *
     * @throws InvalidInputException tutar null veya negatifse
     */
    public void addFine(BigDecimal amount) {
        InputValidator.requireNotNull(amount, "Fine amount");
        if (amount.signum() < 0) {
            throw new InvalidInputException("Fine amount must not be negative.");
        }
        fineBalance = fineBalance.add(amount);
    }

    /**
     * Üyenin cezasının bir kısmını veya tamamını öder.
     *
     * @throws InvalidPaymentException tutar null, sıfır, negatif veya borçtan fazlaysa
     */
    public void payFine(BigDecimal amount) {
        validatePayment(amount);
        fineBalance = fineBalance.subtract(amount);
    }

    private void validatePayment(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidPaymentException("Payment amount must be greater than zero.");
        }
        if (amount.compareTo(fineBalance) > 0) {
            throw new InvalidPaymentException("Payment of " + amount.toPlainString()
                    + " is more than the unpaid fine of " + fineBalance.toPlainString() + ".");
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getFineBalance() {
        return fineBalance;
    }
}
