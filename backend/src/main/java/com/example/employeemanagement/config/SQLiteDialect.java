package com.example.employeemanagement.config;

import java.sql.Types;
import org.hibernate.dialect.Dialect;
import org.hibernate.dialect.identity.IdentityColumnSupport;
import org.hibernate.dialect.identity.IdentityColumnSupportImpl;
import org.hibernate.dialect.unique.DefaultUniqueDelegate;
import org.hibernate.dialect.unique.UniqueDelegate;

/**
 * A minimal Hibernate {@link Dialect} for SQLite.
 *
 * <p>Hibernate 5.6 (used by this project's Spring Boot 2.7.5 parent) does not ship a built-in
 * SQLite dialect, so this class provides just enough of one to support the "local" development
 * profile ({@code application-local.properties}), which uses a file-based SQLite database instead
 * of the MySQL configuration used everywhere else. It is not intended for production use.
 */
public class SQLiteDialect extends Dialect {

  /** Registers the column types SQLite understands, mapped from the standard JDBC types. */
  public SQLiteDialect() {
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

      /**
       * SQLite only auto-populates a column with the internal rowid (and so only supports
       * autoincrement) when the column's type is the *exact* string "integer" used as the column's
       * entire type declaration (its "INTEGER PRIMARY KEY" rowid-alias convention) - not the
       * normally-registered SQL type (e.g. "bigint") followed by a separate identity-type keyword.
       * Returning {@code false} here means {@link #getIdentityColumnString(int)} below fully
       * replaces the column's type in the generated DDL, instead of being appended after it.
       */
      @Override
      public boolean hasDataTypeInIdentityColumn() {
        return false;
      }

      @Override
      public String getIdentitySelectString(String table, String column, int type) {
        return "select last_insert_rowid()";
      }

      @Override
      public String getIdentityColumnString(int type) {
        return "integer";
      }
    };
  }

  @Override
  public boolean supportsSequences() {
    return false;
  }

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
  public String getDropForeignKeyString() {
    return "";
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
  public boolean supportsIfExistsBeforeTableName() {
    return true;
  }

  @Override
  public boolean supportsCascadeDelete() {
    return false;
  }

  @Override
  public UniqueDelegate getUniqueDelegate() {
    return new DefaultUniqueDelegate(this) {
      @Override
      public String getAlterTableToAddUniqueKeyCommand(
          org.hibernate.mapping.UniqueKey uniqueKey, org.hibernate.boot.Metadata metadata) {
        return "";
      }

      @Override
      public String getAlterTableToDropUniqueKeyCommand(
          org.hibernate.mapping.UniqueKey uniqueKey, org.hibernate.boot.Metadata metadata) {
        return "";
      }
    };
  }
}
