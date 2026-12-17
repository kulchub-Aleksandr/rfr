package io.student.rangiffler.model;

import io.student.rangiffler.utils.RandomDataUtils;

public record TestUser(String username, String password) {

  public static TestUser random() {
    return new TestUser(RandomDataUtils.randomUsername(), RandomDataUtils.randomPassword());
  }
}
