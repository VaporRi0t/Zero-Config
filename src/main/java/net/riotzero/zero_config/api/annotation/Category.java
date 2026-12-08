package net.riotzero.zero_config.api.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Puts the field into a named category (tab). Fields without it go into {@code "general"}.<br>
 * Tab title translation key: {@code config.<id>.category.<value>}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Category {
	String value();
}
