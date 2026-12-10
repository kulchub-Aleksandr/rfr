package io.student.rangiffler.config;

public final class TestConfig {

  public static final String FRONT_URL = value(
      "rfr.front.url", "RFR_FRONT_URL", "http://localhost:3001");
  public static final String AUTH_URL = value(
      "rfr.auth.url", "RFR_AUTH_URL", "http://localhost:9001");
  public static final String AUTH_DB_URL = value(
      "rfr.auth.db.url", "RFR_AUTH_DB_URL", "jdbc:mysql://localhost:3306/rangiffler-auth?serverTimezone=UTC");
  public static final String API_DB_URL = value(
      "rfr.api.db.url", "RFR_API_DB_URL", "jdbc:mysql://localhost:3306/rangiffler-api?serverTimezone=UTC");
  public static final String DB_USERNAME = value(
      "rfr.db.username", "RFR_DB_USERNAME", "root");
  public static final String DB_PASSWORD = value(
      "rfr.db.password", "RFR_DB_PASSWORD", "secret");

  private TestConfig() {
  }

  private static String value(String systemProperty, String environmentVariable, String defaultValue) {
    final String fromSystemProperty = System.getProperty(systemProperty);
    if (fromSystemProperty != null && !fromSystemProperty.isBlank()) {
      return fromSystemProperty;
    }
    final String fromEnvironment = System.getenv(environmentVariable);
    if (fromEnvironment != null && !fromEnvironment.isBlank()) {
      return fromEnvironment;
    }
    return defaultValue;
  }
}
