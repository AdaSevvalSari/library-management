package com.library.exception;

/**
 * Materyal şu anda başka bir üyede (ödünçte) olduğu için verilemiyorsa fırlatılır.
 */
public class ItemNotAvailableException extends LibraryException {

    public ItemNotAvailableException(String itemId) {
        super("Item '" + itemId + "' is already on loan and is not available.");
    }
}
