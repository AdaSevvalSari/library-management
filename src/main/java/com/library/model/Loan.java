package com.library.model;

import com.library.exception.InvalidDateException;
import com.library.exception.LoanNotFoundException;
import com.library.util.InputValidator;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Bir materyalin bir üyeye ödünç verilmesi kaydı.
 *
 * Tarihler her zaman parametre olarak gelir; sistem saati (LocalDate.now()) okunmaz.
 * Böylece testlerde "bugün" istediğimiz tarih olabilir.
 */
public class Loan {

    private final LibraryItem item;
    private final Patron patron;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(LibraryItem item, Patron patron, LocalDate borrowDate) {
        this.item = InputValidator.requireNotNull(item, "Item");
        this.patron = InputValidator.requireNotNull(patron, "Patron");
        this.borrowDate = InputValidator.requireNotNull(borrowDate, "Borrow date");
        this.dueDate = borrowDate.plusDays(item.getLoanPeriodDays());
    }

    /**
     * Verilen tarihte kaç gün gecikme olduğunu hesaplar. Gecikme yoksa 0 döner.
     *
     * @param onDate gecikmenin hesaplanacağı tarih (ör. iade günü)
     * @throws InvalidDateException tarih ödünç alma tarihinden önceyse
     */
    public long getOverdueDays(LocalDate onDate) {
        validateNotBeforeBorrowDate(onDate);
        long daysAfterDueDate = ChronoUnit.DAYS.between(dueDate, onDate);
        return Math.max(0, daysAfterDueDate);
    }

    /**
     * @return verilen tarihte materyalin iade süresi geçmişse true
     */
    public boolean isOverdue(LocalDate onDate) {
        return getOverdueDays(onDate) > 0;
    }

    /**
     * Ödünç kaydını iade edildi olarak kapatır.
     *
     * @throws LoanNotFoundException kayıt zaten kapatılmışsa (aktif ödünç kalmamıştır)
     * @throws InvalidDateException  iade tarihi ödünç alma tarihinden önceyse
     */
    public void markAsReturned(LocalDate returnDate) {
        if (isReturned()) {
            throw new LoanNotFoundException(item.getId());
        }
        validateNotBeforeBorrowDate(returnDate);
        this.returnDate = returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    private void validateNotBeforeBorrowDate(LocalDate date) {
        InputValidator.requireNotNull(date, "Date");
        if (date.isBefore(borrowDate)) {
            throw new InvalidDateException("Date " + date + " is before the borrow date " + borrowDate + ".");
        }
    }

    public LibraryItem getItem() {
        return item;
    }

    public Patron getPatron() {
        return patron;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * null döndürmemek için Optional kullanıldı: iade edilmemişse Optional.empty().
     */
    public Optional<LocalDate> getReturnDate() {
        return Optional.ofNullable(returnDate);
    }
}
