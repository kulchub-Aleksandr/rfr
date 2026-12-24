package io.student.rangiffler.data;

import io.student.rangiffler.data.db.Databases;
import io.student.rangiffler.data.db.Jdbc;
import io.student.rangiffler.data.db.Sql;
import io.student.rangiffler.model.TestUser;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

public final class UserFixture implements AutoCloseable {

  private static final PasswordEncoder PASSWORD_ENCODER =
      PasswordEncoderFactories.createDelegatingPasswordEncoder();

  private static final String CREATE_AUTH_USER = Sql.of("auth/create_user.sql");
  private static final String GRANT_AUTHORITY = Sql.of("auth/grant_authority.sql");
  private static final String DELETE_AUTH_AUTHORITY = Sql.of("auth/delete_authority.sql");
  private static final String DELETE_AUTH_USER = Sql.of("auth/delete_user.sql");

  private static final String CREATE_API_USER = Sql.of("api/create_user.sql");
  private static final String SELECT_API_USER_IDS = Sql.of("api/select_user_ids.sql");
  private static final String DELETE_API_FRIENDSHIPS = Sql.of("api/delete_friendships.sql");
  private static final String DELETE_API_PHOTO_LIKES_BY_PHOTO = Sql.of("api/delete_photo_likes_by_photo.sql");
  private static final String DELETE_API_PHOTO_LIKES_BY_LIKE = Sql.of("api/delete_photo_likes_by_like.sql");
  private static final String DELETE_API_PHOTOS = Sql.of("api/delete_photos.sql");
  private static final String DELETE_API_LIKES = Sql.of("api/delete_likes.sql");
  private static final String DELETE_API_STATISTICS = Sql.of("api/delete_statistics.sql");
  private static final String DELETE_API_USER = Sql.of("api/delete_user.sql");

  private final TestUser user;

  public UserFixture(TestUser user) {
    this.user = user;
  }

  public void create() {
    createAuthUser(user);
    try {
      createApiUser(user);
    } catch (Throwable failure) {
      try {
        deleteAuthUser(user);
      } catch (Throwable rollbackFailure) {
        failure.addSuppressed(rollbackFailure);
      }
      throw failure;
    }
  }

  public TestUser user() {
    return user;
  }

  @Override
  public void close() {
    RuntimeException failure = null;
    for (Databases database : List.of(Databases.API, Databases.AUTH)) {
      try {
        delete(database);
      } catch (RuntimeException e) {
        if (failure == null) {
          failure = e;
        } else {
          failure.addSuppressed(e);
        }
      }
    }
    if (failure != null) {
      throw failure;
    }
  }

  private void delete(Databases database) {
    switch (database) {
      case API -> deleteApiUser(user);
      case AUTH -> deleteAuthUser(user);
    }
  }

  private static void createAuthUser(TestUser user) {
    Jdbc.inTransaction(Databases.AUTH, client -> {
      requireOneRow(client.sql(CREATE_AUTH_USER)
          .param("username", user.username())
          .param("password", PASSWORD_ENCODER.encode(user.password()))
          .update(), String.format("Cannot create auth user %s", user.username()));
      grantAuthority(client, user.username(), "read");
      grantAuthority(client, user.username(), "write");
    });
  }

  private static void createApiUser(TestUser user) {
    Jdbc.inTransaction(Databases.API, client -> {
      requireOneRow(client.sql(CREATE_API_USER)
          .param("username", user.username())
          .param("code", "ru")
          .update(), String.format("Cannot create api user %s because country 'ru' is missing", user.username()));
    });
  }

  private static void deleteAuthUser(TestUser user) {
    Jdbc.inTransaction(Databases.AUTH, client -> {
      client.sql(DELETE_AUTH_AUTHORITY)
          .param("username", user.username())
          .update();
      client.sql(DELETE_AUTH_USER)
          .param("username", user.username())
          .update();
    });
  }

  private static void deleteApiUser(TestUser user) {
    Jdbc.inTransaction(Databases.API, client -> {
      final List<byte[]> ids = client.sql(SELECT_API_USER_IDS)
          .param("username", user.username())
          .query((rs, rowNum) -> rs.getBytes("id"))
          .list();
      for (byte[] id : ids) {
        client.sql(DELETE_API_FRIENDSHIPS)
            .param("id", id)
            .update();
        client.sql(DELETE_API_PHOTO_LIKES_BY_PHOTO)
            .param("id", id)
            .update();
        client.sql(DELETE_API_PHOTO_LIKES_BY_LIKE)
            .param("id", id)
            .update();
        client.sql(DELETE_API_PHOTOS)
            .param("id", id)
            .update();
        client.sql(DELETE_API_LIKES)
            .param("id", id)
            .update();
        client.sql(DELETE_API_STATISTICS)
            .param("id", id)
            .update();
        client.sql(DELETE_API_USER)
            .param("id", id)
            .update();
      }
    });
  }

  private static void grantAuthority(JdbcClient client, String username, String authority) {
    requireOneRow(client.sql(GRANT_AUTHORITY)
        .param("authority", authority)
        .param("username", username)
        .update(), String.format("User '%s' was not found in the auth database", username));
  }

  private static void requireOneRow(int updated, String message) {
    if (updated != 1) {
      throw new IllegalStateException(message);
    }
  }
}
