package com.library.model;

import com.library.exception.ItemNotAvailableException;
import com.library.exception.LoanNotFoundException;
import com.library.util.InputValidator;

/**
 * Kütüphanedeki tüm materyallerin (kitap, DVD, dergi) ortak atası.
 *
 * Ödünç süresi materyal tipine göre değiştiği için getLoanPeriodDays() abstract bırakıldı.
 * Her alt sınıf kendi süresini verir (polimorfizm). Yeni bir materyal tipi eklemek için
 * sadece yeni bir alt sınıf yazmak yeterlidir, bu sınıf değişmez (Open/Closed).
 */
public abstract class LibraryItem {

    private final String id;
    private final String title;
    private boolean available;

    protected LibraryItem(String id, String title) {
        this.id = InputValidator.requireText(id, "Item id");
        this.title = InputValidator.requireText(title, "Item title");
        this.available = true;
    }

    /**
     * @return bu materyal tipinin kaç gün ödünç verilebileceği
     */
    public abstract int getLoanPeriodDays();

    /**
     * Materyali "ödünçte" olarak işaretler.
     *
     * @throws ItemNotAvailableException materyal zaten ödünçteyse
     */
    public void markAsBorrowed() {
        if (!available) {
            throw new ItemNotAvailableException(id);
        }
        available = false;
    }

    /**
     * Materyali tekrar "rafta" olarak işaretler.
     *
     * @throws LoanNotFoundException materyal zaten raftaysa (ödünç verilmemişse)
     */
    public void markAsReturned() {
        if (available) {
            throw new LoanNotFoundException(id);
        }
        available = true;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isAvailable() {
        return available;
    }
}
