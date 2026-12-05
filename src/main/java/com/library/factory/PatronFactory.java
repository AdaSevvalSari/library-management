package com.library.factory;

import com.library.model.Patron;
import com.library.model.PatronType;
import com.library.policy.FacultyPolicy;
import com.library.policy.PatronPolicy;
import com.library.policy.StudentPolicy;
import com.library.util.InputValidator;

/**
 * Üye nesnelerini doğru kural (policy) ile oluşturan sınıf (Factory pattern).
 *
 * Bir öğrenciye yanlışlıkla akademisyen kuralı verilmesini engeller:
 * tip ile policy eşleştirmesi sadece burada yapılır.
 */
public final class PatronFactory {

    private PatronFactory() {
        // Sadece static metot var, nesne oluşturulmasın.
    }

    /**
     * @param type üye tipi (öğrenci / akademisyen)
     * @param id   üyenin benzersiz id'si
     * @param name üyenin adı
     * @return tipe uygun kurallarla oluşturulmuş Patron
     * @throws com.library.exception.InvalidInputException tip null ise veya id/ad boşsa
     */
    public static Patron create(PatronType type, String id, String name) {
        InputValidator.requireNotNull(type, "Patron type");
        return new Patron(id, name, policyFor(type));
    }

    private static PatronPolicy policyFor(PatronType type) {
        return switch (type) {
            case STUDENT -> new StudentPolicy();
            case FACULTY -> new FacultyPolicy();
        };
    }
}
