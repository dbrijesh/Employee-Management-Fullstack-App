package com.example.employeemanagement.config;

import java.sql.Types;
import org.hibernate.dialect.Dialect;
import org.hibernate.dialect.identity.IdentityColumnSupport;
import org.hibernate.dialect.identity.IdentityColumnSupportImpl;

/**
 * Minimal Hibernate {@link Dialect} for SQLite, used only by the {@code local} Spring profile
 * (see {@code application-local.properties}) so the backend can run against a local SQLite file
 * instead of MySQL.
 *
 * <p>Hibernate does not ship a SQLite dialect for the 5.6.x line that Spring Boot 2.7.5 pins (the
 * official {@code hibernate-community-dialects} module, which includes one, only exists for
 * Hibernate 6+), so this hand-rolled dialect covers just the column types and identity-generation
 * behaviour this application's entities need.
 */
public class SQLiteDialect extends Dialect {

  /** Registers the column types this application's entities actually use. */
  public SQLiteDialect() {
    super();
    registerColumnType(Types.BIT, "integer");
    registerColumnType(Types.TINYINT, "tinyint");
    registerColumnType(Types.SMALLINT, "smallint");
    registerColumnType(Types.INTEGER, "integer");
    registerColumnType(Types.BIGINT, "bigint");
    registerColumnType(Types.FLOAT, "float");
    registerColumnType(Types.REAL, "real");
    registerColumnType(Types.DOUBLE, "double");
    registerColumnType(Types.NUMERIC, "numeric");
    registerColumnType(Types.DECIMAL, "decimal");
    registerColumnType(Types.CHAR, "char");
    registerColumnType(Types.VARCHAR, "varchar");
    registerColumnType(Types.LONGVARCHAR, "longvarchar");
    registerColumnType(Types.DATE, "date");
    registerColumnType(Types.TIME, "time");
    registerColumnType(Types.TIMESTAMP, "timestamp");
    registerColumnType(Types.BINARY, "blob");
    registerColumnType(Types.VARBINARY, "blob");
    registerColumnType(Types.LONGVARBINARY, "blob");
    registerColumnType(Types.BLOB, "blob");
    registerColumnType(Types.CLOB, "clob");
    registerColumnType(Types.BOOLEAN, "integer");
  }

  @Override
  public IdentityColumnSupport getIdentityColumnSupport() {
    return new IdentityColumnSupportImpl() {
      @Override
      public boolean supportsIdentityColumns() {
        return true;
      }

      @Override
      public String getIdentityColumnString(int type) {
        return "integer";
      }

      @Override
      public String getIdentityInsertString() {
        return "null";
      }

      @Override
      public boolean hasDataTypeInIdentityColumn() {
        return false;
      }

      @Override
      public String getIdentitySelectString(String table, String column, int type) {
        return "select last_insert_rowid()";
      }
    };
  }

  @Override
  public boolean supportsLimit() {
    return true;
  }

  @Override
  public String getLimitString(String query, boolean hasOffset) {
    return query + (hasOffset ? " limit ? offset ?" : " limit ?");
  }

  /**
   * SQLite has no ADD/DROP CONSTRAINT support, so {@code hasAlterTable() == false} keeps Hibernate
   * from emitting the foreign-key/unique-constraint ALTER statements it uses on other dialects
   * (CREATE TABLE columns still exist without an enforced FK, which is fine for local/dev use).
   * {@code ddl-auto=update} still calls {@link #getAddColumnString()} directly (independent of
   * {@code hasAlterTable}) whenever it detects a column missing from an existing local database
   * file, so that one is still implemented - SQLite does support plain {@code ADD COLUMN}.
   */
  @Override
  public boolean hasAlterTable() {
    return false;
  }

  @Override
  public boolean dropConstraints() {
    return false;
  }

  @Override
  public String getAddColumnString() {
    return "add column";
  }

  @Override
  public String getForUpdateString() {
    return "";
  }

  @Override
  public boolean supportsOuterJoinForUpdate() {
    return false;
  }

  @Override
  public boolean supportsCascadeDelete() {
    return false;
  }
}
