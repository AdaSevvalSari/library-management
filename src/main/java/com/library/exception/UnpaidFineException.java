package com.library.exception;

import java.math.BigDecimal;

/**
 * Üyenin ödenmemiş cezası varken yeni bir materyal ödünç almaya çalışması durumunda fırlatılır.
 */
public class UnpaidFineException extends LibraryException {

    public UnpaidFineException(String patronId, BigDecimal unpaidAmount) {
        super("Patron '" + patronId + "' has an unpaid fine of " + unpaidAmount.toPlainString()
                + " and cannot borrow new items.");
    }
}
