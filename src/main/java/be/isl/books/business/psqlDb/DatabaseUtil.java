package be.isl.books.business.psqlDb;

import java.lang.reflect.Field;

import be.isl.books.entity.IEntity;
import be.isl.books.util.TableDB;
import be.isl.books.util.ColumnDB;
import be.isl.books.util.FormatterUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static be.isl.books.util.ViewUtil.getPrimaryKeyField;

/**
 * Utilitaire pour la gestion générique des opérations JDBC sur les entités du modèle.
 * Permet l'insertion, la mise à jour, la suppression, la recherche et le mapping des entités
 * à partir de la base de données en utilisant les annotations personnalisées.
 *
 * @author lonne
 */
public class DatabaseUtil {

    /**
     * Insère une entité dans la base de données.
     * @param conn connexion JDBC
     * @param model entité à insérer
     * @throws SQLException en cas d'erreur SQL
     */
    public static void insert(Connection conn, IEntity model) throws SQLException {
        Class<?> clazz = model.getClass();

        // 1. Lire l'annotation @TableDB
        TableDB tableAnnotation = clazz.getAnnotation(TableDB.class);
        if (tableAnnotation == null) {
            throw new IllegalArgumentException("La classe " + clazz.getSimpleName() + " n'a pas @TableDB");
        }
        String tableName = tableAnnotation.value();

        // 2. Collecter colonnes et valeurs insérables
        List<String> columnNames = new ArrayList<>();
        List<Object> values = new ArrayList<>();

        for (Field field : clazz.getDeclaredFields()) {
            ColumnDB columnAnnotation = field.getAnnotation(ColumnDB.class);

            if (columnAnnotation == null || !columnAnnotation.insertable()) {
                continue;
            }

            field.setAccessible(true);
            try {
                Object value = field.get(model);

                if (value == null) {
                    if (!columnAnnotation.nullable()) {
                        throw new IllegalArgumentException("Le champ '" + columnAnnotation.value() + "' ne peut pas être null.");
                    }
                }
                columnNames.add(columnAnnotation.value());
                values.add(value);


            } catch (IllegalAccessException e) {
                throw new RuntimeException("Erreur d'accès au champ : " + field.getName(), e);
            }
        }

        if (columnNames.isEmpty()) {
            throw new IllegalArgumentException("Aucune colonne insérable pour " + clazz.getSimpleName());
        }

        // 3. Générer la requête SQL
        String columnsPart = String.join(", ", columnNames);
        String placeholdersPart = String.join(", ", columnNames.stream().map(c -> "?").toList());

        String sql = "INSERT INTO " + tableName + " (" + columnsPart + ") VALUES (" + placeholdersPart + ")";


        // 4. Exécuter la requête préparée
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.size(); i++) {
                stmt.setObject(i + 1, values.get(i));
            }
            stmt.executeUpdate();
        }
    }

    /**
     * Récupère toutes les entités d'une table.
     * @param conn connexion JDBC
     * @param clazz classe de l'entité
     * @return liste des entités
     * @throws SQLException en cas d'erreur SQL
     */
    public static <T extends IEntity> List<T> getAll(Connection conn, Class<T> clazz) throws SQLException {
        TableDB tableAnnotation = clazz.getAnnotation(TableDB.class);
        if (tableAnnotation == null) {
            throw new IllegalArgumentException("La classe " + clazz.getSimpleName() + " n'a pas @TableDB");
        }

        String sql = "SELECT * FROM " + tableAnnotation.value();
        List<T> results = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                results.add(mapResultSetToEntity(rs, clazz));
            }
        }

        return results;
    }

    /**
     * Mappe toutes les lignes d'un ResultSet vers une liste d'entités.
     * @param rs ResultSet JDBC
     * @param clazz classe de l'entité
     * @return liste des entités
     */
    public static <T extends IEntity> List<T> mapResultSetToEntityList(ResultSet rs, Class<T> clazz) {
        List<T> entities = new ArrayList<>();
        try {
            while (rs.next()) {
                entities.add(mapResultSetToEntity(rs, clazz));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de mappage ResultSet -> " + clazz.getSimpleName(), e);
        }
        return entities;
    }

    /**
     * Mappe la ligne courante d'un ResultSet vers une entité.
     * @param rs ResultSet JDBC
     * @param clazz classe de l'entité
     * @return entité mappée
     */
    public static <T extends IEntity> T mapResultSetToEntity(ResultSet rs, Class<T> clazz) {
        try {
            T entity = clazz.getDeclaredConstructor().newInstance();

            for (Field field : clazz.getDeclaredFields()) {
                ColumnDB column = field.getAnnotation(ColumnDB.class);
                if (column != null) {
                    field.setAccessible(true);

                    // Vérifier si la colonne existe dans le ResultSet avant d'essayer de la lire
                    try {
                        rs.findColumn(column.value());
                    } catch (SQLException e) {
                        continue;
                    }

                    Object raw = rs.getObject(column.value());
                    Object value = FormatterUtil.convertFromJdbcToType(field.getType(), raw);

                    field.set(entity, value);
                }
            }

            return entity;
        } catch (Exception e) {
            throw new RuntimeException("Erreur de mappage ResultSet -> " + clazz.getSimpleName(), e);
        }
    }

    /**
     * Recherche des entités selon des critères dynamiques.
     * @param conn connexion JDBC
     * @param clazz classe de l'entité
     * @param criteria map de critères (champ, valeur)
     * @return liste des entités correspondantes
     */
    public static <T extends IEntity> List<T> searchByCriteria(Connection conn, Class<T> clazz, Map<Field, String> criteria) {
        TableDB tableAnnotation = clazz.getAnnotation(TableDB.class);
        if (tableAnnotation == null) {
            throw new IllegalArgumentException("La classe " + clazz.getSimpleName() + " n'a pas @TableDB");
        }

        List<Object> values = new ArrayList<>();
        String sql = "SELECT * FROM " + tableAnnotation.value() + " WHERE 1=1" + createWhereClauseForAllCriterias(criteria, values);

        List<T> results = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.size(); i++) {
                stmt.setObject(i + 1, values.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToEntity(rs, clazz));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche par critères", e);
        }

        return results;
    }

    /**
     * Construit la clause WHERE pour tous les critères.
     * @param criteria map de critères (champ, valeur)
     * @param values liste des valeurs à injecter dans le PreparedStatement
     * @return clause WHERE SQL (ex: " AND titre ILIKE ? AND prix > ?")
     */
    private static String createWhereClauseForAllCriterias(Map<Field, String> criteria, List<Object> values) {
        StringBuilder where = new StringBuilder();
        for (Map.Entry<Field, String> entry : criteria.entrySet()) {
            String clause = createWhereClauseForCriteria(entry.getKey(), entry.getValue(), values);
            where.append(" AND ").append(clause);
        }
        return where.toString();
    }

    /**
     * Construit la clause WHERE pour un critère.
     * Détermine l'opérateur (par défaut "=" pour les types non String, "ILIKE" pour String).
     * Si le critère commence par "=", ">", "<", utilise cet opérateur.
     * Convertit la valeur en type Java attendu via FormatterUtil.
     * @param field champ concerné
     * @param value valeur du critère (ex: "=foo", ">10", "bar")
     * @param values liste des valeurs à injecter dans le PreparedStatement
     * @return clause WHERE SQL pour ce champ (ex: "titre ILIKE ?", "prix > ?")
     */
    private static String createWhereClauseForCriteria(Field field, String value, List<Object> values) {
        ColumnDB col = field.getAnnotation(ColumnDB.class);
        if (col == null) {
            throw new IllegalArgumentException("Le champ " + field.getName() + " n'a pas @ColumnDB");
        }

        String v = (value == null) ? "" : value.trim();
        String operator;
        String raw;

        if ((field.getType() == String.class)){
            if (v.startsWith("=")) {
                operator = "=";
                raw = v.substring(1).trim();          // "=foo" -> "foo"
            } else {
                operator = "ILIKE";                   // par défaut pour String
                raw = "%" + v + "%";
            }
        } else {
            String op = v.isEmpty() ? "" : v.substring(0, 1);
            if ("=><".contains(op)) {
                operator = op;
                raw = v.substring(1).trim();          // ">10" / "<5" / "=3" -> "10"/"5"/"3"
            } else {
                operator = "=";                       // défaut pour non-String
                raw = v;
            }
        }
        Object paramValue;
        try {
            paramValue = FormatterUtil.convertFromStringToType(field.getType(), raw);
        } catch (Exception e) {
            throw new IllegalArgumentException("Valeur invalide pour le champ " + field.getName() + " : " + raw, e);
        }
        values.add(paramValue);

        return col.value() + " " + operator + " ?";
    }



    /**
     * Met à jour un champ spécifique d'une entité dans la base de données à partir de l'id.
     *
     * @param conn   connexion JDBC
     * @param id     identifiant de l'entité à mettre à jour
     * @param key    champ à modifier (Field)
     * @param value  nouvelle valeur à appliquer
     * @throws SQLException en cas d'erreur SQL
     */
    public static <T extends IEntity> void update(Connection conn, int id, Field key, Object value) throws SQLException {
        Class<?> clazz = key.getDeclaringClass();

        TableDB tableAnnotation = clazz.getAnnotation(TableDB.class);
        if (tableAnnotation == null) {
            throw new IllegalArgumentException("La classe " + clazz.getSimpleName() + " n'a pas @TableDB");
        }
        String tableName = tableAnnotation.value();

        // Utilise getPrimaryKeyField pour trouver la colonne clé primaire
        Field pkField = getPrimaryKeyField(clazz);
        ColumnDB pkAnnotation = pkField.getAnnotation(ColumnDB.class);
        String idColumn = pkAnnotation.value();

        // Trouver le nom de la colonne à modifier
        ColumnDB keyAnnotation = key.getAnnotation(ColumnDB.class);
        if (keyAnnotation == null) {
            throw new IllegalArgumentException("Le champ " + key.getName() + " n'a pas @ColumnDB");
        }
        String keyColumn = keyAnnotation.value();

        // Vérification nullable
        if (!keyAnnotation.nullable() && (value == null || (value instanceof String && ((String) value).isEmpty()))) {
            throw new IllegalArgumentException("Le champ '" + keyColumn + "' ne peut pas être vide.");
        }

        String sql = "UPDATE " + tableName + " SET " + keyColumn + " = ? WHERE " + idColumn + " = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (value == null || (value instanceof String && ((String) value).isEmpty())) {
                stmt.setNull(1, java.sql.Types.NULL);
            } else {
                stmt.setObject(1, value);
            }
            stmt.setObject(2, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Supprime une entité par son identifiant.
     * @param conn connexion JDBC
     * @param clazz classe de l'entité
     * @param id identifiant de l'entité à supprimer
     * @throws SQLException en cas d'erreur SQL
     */
    public static <T extends IEntity> void delete(Connection conn, Class<T> clazz, int id) throws SQLException {
        TableDB tableAnnotation = clazz.getAnnotation(TableDB.class);
        if (tableAnnotation == null) {
            throw new IllegalArgumentException("La classe " + clazz.getSimpleName() + " n'a pas @TableDB");
        }
        String tableName = tableAnnotation.value();

        // Utilise getPrimaryKeyField pour trouver la colonne clé primaire
        Field pkField = getPrimaryKeyField(clazz);
        ColumnDB pkAnnotation = pkField.getAnnotation(ColumnDB.class);
        String idColumn = pkAnnotation.value();

        String sql = "DELETE FROM " + tableName + " WHERE " + idColumn + " = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, id);
            stmt.executeUpdate();
        }
        catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de l'entité " + clazz.getSimpleName() + " avec ID " + id, e);
        }
    }
}
