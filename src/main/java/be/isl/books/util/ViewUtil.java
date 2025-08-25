package be.isl.books.util;

import java.lang.reflect.Field;

public class ViewUtil {

    public static Field getPrimaryKeyField(Class<?> clazz) {
        for (Field field : clazz.getDeclaredFields()) {
            ColumnDB col = field.getAnnotation(ColumnDB.class);
            if (col != null && col.primaryKey()) {
                return field;
            }
        }
        throw new IllegalArgumentException("Aucune clé primaire trouvée pour " + clazz.getSimpleName());
    }
}
