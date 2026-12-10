package io.student.rangiffler.model;

public record TestUser(String username, String password) {

  private static final String DEFAULT_PASSWORD = "qwerty12";

  public static TestUser random() {
    final String suffix = Long.toString(System.nanoTime(), 36);
    return new TestUser("qa_" + suffix, DEFAULT_PASSWORD);
  }
}
