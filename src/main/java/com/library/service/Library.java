package com.library.service;

import com.library.event.LoanListener;
import com.library.exception.BorrowLimitExceededException;
import com.library.exception.DuplicateItemException;
import com.library.exception.DuplicatePatronException;
import com.library.exception.ItemNotFoundException;
import com.library.exception.LoanNotFoundException;
import com.library.exception.PatronNotFoundException;
import com.library.exception.UnpaidFineException;
import com.library.model.LibraryItem;
import com.library.model.Loan;
import com.library.model.Patron;
import com.library.policy.FineCalculator;
import com.library.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kütüphane işlemlerinin tek giriş noktası (Facade pattern).
 *
 * Dışarıdaki kod materyalleri, üyeleri, ödünç kayıtlarını ve ceza hesabını tek tek
 * bilmek zorunda kalmaz; "borrowItem", "returnItem" gibi basit metotları çağırır.
 *
 * Ceza hesaplama kuralı constructor'dan FineCalculator arayüzü olarak gelir
 * (Dependency Injection). Library hangi somut hesaplayıcının kullanıldığını bilmez
 * (Dependency Inversion).
 *
 * Ödünç verme ve iade olaylarında kayıtlı LoanListener'lara haber verir (Observer pattern).
 *
 * Tüm metotlar null veya boş bir id / tarih aldığında InvalidInputException fırlatır.
 */
public class Library {

    private final Map<String, LibraryItem> itemsById = new HashMap<>();
    private final Map<String, Patron> patronsById = new HashMap<>();
    private final List<Loan> loans = new ArrayList<>();
    private final List<LoanListener> listeners = new ArrayList<>();
    private final FineCalculator fineCalculator;

    public Library(FineCalculator fineCalculator) {
        this.fineCalculator = InputValidator.requireNotNull(fineCalculator, "Fine calculator");
    }

    /**
     * Ödünç verme ve iade olaylarını dinleyecek bir dinleyici ekler.
     *
     * @throws com.library.exception.InvalidInputException dinleyici null ise
     */
    public void addListener(LoanListener listener) {
        listeners.add(InputValidator.requireNotNull(listener, "Listener"));
    }

    /**
     * Kütüphaneye yeni bir materyal ekler.
     *
     * @throws DuplicateItemException aynı id ile materyal zaten varsa
     */
    public void addItem(LibraryItem item) {
        InputValidator.requireNotNull(item, "Item");
        if (itemsById.containsKey(item.getId())) {
            throw new DuplicateItemException(item.getId());
        }
        itemsById.put(item.getId(), item);
    }

    /**
     * Kütüphaneye yeni bir üye kaydeder.
     *
     * @throws DuplicatePatronException aynı id ile üye zaten kayıtlıysa
     */
    public void registerPatron(Patron patron) {
        InputValidator.requireNotNull(patron, "Patron");
        if (patronsById.containsKey(patron.getId())) {
            throw new DuplicatePatronException(patron.getId());
        }
        patronsById.put(patron.getId(), patron);
    }

    /**
     * Üyeye bir materyal ödünç verir.
     *
     * @return oluşturulan ödünç kaydı
     * @throws PatronNotFoundException                         üye yoksa
     * @throws ItemNotFoundException                           materyal yoksa
     * @throws UnpaidFineException                             üyenin ödenmemiş cezası varsa
     * @throws BorrowLimitExceededException                    üye limitine ulaştıysa
     * @throws com.library.exception.ItemNotAvailableException materyal zaten ödünçteyse
     */
    public Loan borrowItem(String patronId, String itemId, LocalDate borrowDate) {
        InputValidator.requireNotNull(borrowDate, "Borrow date");
        Patron patron = findPatron(patronId);
        LibraryItem item = findItem(itemId);

        checkPatronCanBorrow(patron);
        item.markAsBorrowed();

        Loan loan = new Loan(item, patron, borrowDate);
        loans.add(loan);
        listeners.forEach(listener -> listener.onItemBorrowed(loan));
        return loan;
    }

    /**
     * Materyali iade alır. Gecikme varsa cezayı üyenin bakiyesine ekler.
     *
     * @return bu iade için kesilen ceza (gecikme yoksa sıfır)
     * @throws LoanNotFoundException                      materyal ödünçte değilse
     * @throws com.library.exception.InvalidDateException iade tarihi ödünç tarihinden önceyse
     */
    public BigDecimal returnItem(String itemId, LocalDate returnDate) {
        Loan loan = findActiveLoan(itemId);
        BigDecimal fine = fineCalculator.calculateFine(loan, returnDate);

        loan.markAsReturned(returnDate);
        loan.getItem().markAsReturned();
        loan.getPatron().addFine(fine);
        listeners.forEach(listener -> listener.onItemReturned(loan, fine));
        return fine;
    }

    /**
     * Henüz iade edilmemiş bir materyalin verilen tarihteki gecikme cezasını hesaplar.
     * Hiçbir şeyi değiştirmez, sadece hesaplar.
     *
     * @throws LoanNotFoundException                      materyal ödünçte değilse
     * @throws com.library.exception.InvalidDateException tarih ödünç tarihinden önceyse
     */
    public BigDecimal calculateOverdueFine(String itemId, LocalDate onDate) {
        Loan loan = findActiveLoan(itemId);
        return fineCalculator.calculateFine(loan, onDate);
    }

    /**
     * Üyenin cezasını öder.
     *
     * @throws PatronNotFoundException                       üye yoksa
     * @throws com.library.exception.InvalidPaymentException tutar geçersizse
     */
    public void payFine(String patronId, BigDecimal amount) {
        findPatron(patronId).payFine(amount);
    }

    /**
     * @return üyenin şu anda elinde olan (iade etmediği) materyal sayısı
     * @throws PatronNotFoundException üye yoksa
     */
    public int countActiveLoans(String patronId) {
        Patron patron = findPatron(patronId);
        return (int) loans.stream()
                .filter(loan -> !loan.isReturned())
                .filter(loan -> loan.getPatron() == patron)
                .count();
    }

    // ----- Yardımcı (private) metotlar -----

    private void checkPatronCanBorrow(Patron patron) {
        if (patron.hasUnpaidFine()) {
            throw new UnpaidFineException(patron.getId(), patron.getFineBalance());
        }
        if (countActiveLoans(patron.getId()) >= patron.getBorrowLimit()) {
            throw new BorrowLimitExceededException(patron.getId(), patron.getBorrowLimit());
        }
    }

    // Arama metotları önce id'nin boş olmadığını kontrol eder.
    // Böylece boş/null id için "bulunamadı" yerine daha doğru olan InvalidInputException fırlatılır.

    private Patron findPatron(String patronId) {
        InputValidator.requireText(patronId, "Patron id");
        Patron patron = patronsById.get(patronId);
        if (patron == null) {
            throw new PatronNotFoundException(patronId);
        }
        return patron;
    }

    private LibraryItem findItem(String itemId) {
        InputValidator.requireText(itemId, "Item id");
        LibraryItem item = itemsById.get(itemId);
        if (item == null) {
            throw new ItemNotFoundException(itemId);
        }
        return item;
    }

    private Loan findActiveLoan(String itemId) {
        InputValidator.requireText(itemId, "Item id");
        return loans.stream()
                .filter(loan -> !loan.isReturned())
                .filter(loan -> loan.getItem().getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new LoanNotFoundException(itemId));
    }
}
