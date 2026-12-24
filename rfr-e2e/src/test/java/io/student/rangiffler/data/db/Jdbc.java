package io.student.rangiffler.data.db;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Consumer;
import java.util.function.Function;

public final class Jdbc {

  private Jdbc() {
  }

  public static JdbcClient client(Databases database) {
    return JdbcClient.create(database.dataSource());
  }

  public static void inTransaction(Databases database, Consumer<JdbcClient> action) {
    transactionTemplate(database).executeWithoutResult(status -> action.accept(client(database)));
  }

  public static <T> T inTransaction(Databases database, Function<JdbcClient, T> action) {
    return transactionTemplate(database).execute(status -> action.apply(client(database)));
  }

  private static TransactionTemplate transactionTemplate(Databases database) {
    return new TransactionTemplate(database.transactionManager());
  }
}
