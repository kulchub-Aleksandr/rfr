package io.student.rangiffler.config;

public final class TestConfig {

  public static final String FRONT_URL = value(
      "rfr.front.url", "RFR_FRONT_URL", "http://localhost:3001");
  public static final String AUTH_URL = value(
      "rfr.auth.url", "RFR_AUTH_URL", "http://localhost:9001");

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
