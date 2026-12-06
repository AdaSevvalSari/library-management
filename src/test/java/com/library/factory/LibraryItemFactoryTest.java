package com.library.factory;

import com.library.exception.InvalidInputException;
import com.library.model.Book;
import com.library.model.Dvd;
import com.library.model.ItemType;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LibraryItemFactoryTest {

    @Test
    void create_bookType_returnsBook() {
        assertInstanceOf(Book.class, LibraryItemFactory.create(ItemType.BOOK, "B1", "Clean Code"));
    }

    @Test
    void create_dvdType_returnsDvd() {
        assertInstanceOf(Dvd.class, LibraryItemFactory.create(ItemType.DVD, "D1", "Inception"));
    }

    @Test
    void create_magazineType_returnsMagazine() {
        assertInstanceOf(Magazine.class, LibraryItemFactory.create(ItemType.MAGAZINE, "M1", "Time"));
    }

    @Test
    void create_validInput_keepsId() {
        LibraryItem item = LibraryItemFactory.create(ItemType.BOOK, "B1", "Clean Code");

        assertEquals("B1", item.getId());
    }

    @Test
    void create_validInput_keepsTitle() {
        LibraryItem item = LibraryItemFactory.create(ItemType.BOOK, "B1", "Clean Code");

        assertEquals("Clean Code", item.getTitle());
    }

    @Test
    void create_nullType_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> LibraryItemFactory.create(null, "B1", "Clean Code"));
    }

    @Test
    void create_blankId_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> LibraryItemFactory.create(ItemType.BOOK, "", "Clean Code"));
    }
}
