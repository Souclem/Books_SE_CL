package be.isl.books.util;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ColumnDB {
    String value(); // nom de la colonne PSQL
    boolean nullable() default true;
    boolean insertable() default true;
    boolean unique() default false;
    boolean primaryKey() default false;
}
