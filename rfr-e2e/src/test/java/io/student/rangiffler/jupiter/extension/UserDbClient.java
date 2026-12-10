package io.student.rangiffler.jupiter.extension;

import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.model.TestUser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.sql.DataSource;
import java.util.List;

public final class UserDbClient {

  private final JdbcTemplate authJdbc;
  private final JdbcTemplate apiJdbc;
  private final PasswordEncoder passwordEncoder;

  public UserDbClient() {
    this.authJdbc = new JdbcTemplate(dataSource(TestConfig.AUTH_DB_URL));
    this.apiJdbc = new JdbcTemplate(dataSource(TestConfig.API_DB_URL));
    this.passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

  public void create(TestUser user) {
    authJdbc.update("""
        insert into `user` (username, password, enabled, account_non_expired, account_non_locked,
                           credentials_non_expired)
        values (?, ?, true, true, true, true)
        """, user.username(), passwordEncoder.encode(user.password()));
    grantAuthority(user.username(), "read");
    grantAuthority(user.username(), "write");

    final int created = apiJdbc.update("""
        insert into `user` (username, country_id)
        select ?, id from `country` where code = ?
        """, user.username(), "ru");
    if (created == 0) {
      throw new IllegalStateException("Country 'ru' was not found in the API database");
    }
  }

  public void delete(TestUser user) {
    authJdbc.update("""
        delete from `authority`
        where user_id = (select id from `user` where username = ?)
        """, user.username());
    authJdbc.update("delete from `user` where username = ?", user.username());

    final List<byte[]> ids = apiJdbc.queryForList(
        "select id from `user` where username = ?", byte[].class, user.username());
    for (byte[] id : ids) {
      apiJdbc.update("delete from `friendship` where requester_id = ? or addressee_id = ?", id, id);
      apiJdbc.update("delete from `photo_like` where photo_id in (select id from `photo` where user_id = ?)", id);
      apiJdbc.update("delete from `photo_like` where like_id in (select id from `like` where user_id = ?)", id);
      apiJdbc.update("delete from `photo` where user_id = ?", id);
      apiJdbc.update("delete from `like` where user_id = ?", id);
      apiJdbc.update("delete from `statistic` where user_id = ?", id);
      apiJdbc.update("delete from `user` where id = ?", id);
    }
  }

  private void grantAuthority(String username, String authority) {
    final int created = authJdbc.update("""
        insert into `authority` (user_id, authority)
        select id, ? from `user` where username = ?
        """, authority, username);
    if (created == 0) {
      throw new IllegalStateException("User '" + username + "' was not found in the auth database");
    }
  }

  private static DataSource dataSource(String url) {
    final DriverManagerDataSource dataSource =
        new DriverManagerDataSource(url, TestConfig.DB_USERNAME, TestConfig.DB_PASSWORD);
    dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
    return dataSource;
  }
}
