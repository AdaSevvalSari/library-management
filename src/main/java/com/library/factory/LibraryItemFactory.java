package com.library.factory;

import com.library.model.Book;
import com.library.model.Dvd;
import com.library.model.ItemType;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.util.InputValidator;

/**
 * Materyal nesnelerini tek bir yerden oluşturan sınıf (Factory pattern).
 *
 * Kullanan kod "new Book(...)" gibi somut sınıfları bilmek zorunda kalmaz,
 * sadece ItemType verir. Hangi sınıfın üretileceği kararı burada toplanır.
 */
public final class LibraryItemFactory {

    private LibraryItemFactory() {
        // Sadece static metot var, nesne oluşturulmasın.
    }

    /**
     * @param type  oluşturulacak materyal tipi
     * @param id    materyalin benzersiz id'si
     * @param title materyalin başlığı
     * @return tipe uygun LibraryItem nesnesi
     * @throws com.library.exception.InvalidInputException tip null ise veya id/başlık boşsa
     */
    public static LibraryItem create(ItemType type, String id, String title) {
        InputValidator.requireNotNull(type, "Item type");
        return switch (type) {
            case BOOK -> new Book(id, title);
            case DVD -> new Dvd(id, title);
            case MAGAZINE -> new Magazine(id, title);
        };
    }
}
