package no.nav.ezbrev.exception;

import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;

public class EzbrevAssert {

    public static void notNullFunc(@Nullable Object object, String message) throws EzbrevFunctionalException {
        if (object == null) {
            throw new EzbrevFunctionalException(message, new Exception(), message, HttpStatus.BAD_REQUEST);
        }
    }

    public static void hasText(@Nullable String text, String message) throws EzbrevFunctionalException {
        if (!StringUtils.hasText(text)) {
            throw new EzbrevFunctionalException(message, new Exception(), message, HttpStatus.BAD_REQUEST);
        }
    }



    public static void notNullTech(@Nullable Object object, String message) throws EzbrevTechnicalException {
        if (object == null) {
            throw new EzbrevTechnicalException(message, new Exception(), message, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public static void notEmptyFunc(@Nullable Collection<?> collection, String message) throws EzbrevFunctionalException{
        if (CollectionUtils.isEmpty(collection)) {
            throw new EzbrevFunctionalException(message, new Exception(), message, HttpStatus.BAD_REQUEST);
        }
    }
    public static void hasText(@Nullable String text, String message) throws EzbrevFunctionalException{
        if (!StringUtils.hasText(text)) {
            throw new  EzbrevFunctionalException(message, new Exception(), message, HttpStatus.BAD_REQUEST);
        }
    }
}

