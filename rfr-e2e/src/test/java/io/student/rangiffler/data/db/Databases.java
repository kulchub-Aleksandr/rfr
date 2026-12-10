package io.student.rangiffler.data.db;

import io.student.rangiffler.config.TestConfig;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

public enum Databases {

  AUTH(TestConfig.AUTH_DB_URL),
  API(TestConfig.API_DB_URL);

  private final DataSource dataSource;

  Databases(String url) {
    this.dataSource = dataSource(url);
  }

  public DataSource dataSource() {
    return dataSource;
  }

  public PlatformTransactionManager transactionManager() {
    return new DataSourceTransactionManager(dataSource);
  }

  private static DataSource dataSource(String url) {
    final DriverManagerDataSource dataSource =
        new DriverManagerDataSource(url, TestConfig.DB_USERNAME, TestConfig.DB_PASSWORD);
    dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
    return dataSource;
  }
}
