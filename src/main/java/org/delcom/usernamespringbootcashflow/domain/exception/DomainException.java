package org.delcom.usernamespringbootcashflow.domain.exception;

/** Exception checked dasar untuk seluruh kegagalan aturan bisnis. */
public class DomainException extends Exception {
    public DomainException(String message) {
        super(message);
    }
}
