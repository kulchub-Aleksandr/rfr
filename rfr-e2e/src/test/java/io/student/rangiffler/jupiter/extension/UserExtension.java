package io.student.rangiffler.jupiter.extension;

import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.model.TestUser;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.util.ArrayList;
import java.util.List;

public class UserExtension implements ParameterResolver, AfterEachCallback {

  private static final ExtensionContext.Namespace NAMESPACE =
      ExtensionContext.Namespace.create(UserExtension.class);
  private static final String USERS_KEY = "users";

  private final UserDbClient userDbClient = new UserDbClient();

  @Override
  public boolean supportsParameter(ParameterContext parameterContext,
                                   ExtensionContext extensionContext) throws ParameterResolutionException {
    return parameterContext.isAnnotated(User.class)
        && TestUser.class.isAssignableFrom(parameterContext.getParameter().getType());
  }

  @Override
  public Object resolveParameter(ParameterContext parameterContext,
                                 ExtensionContext extensionContext) throws ParameterResolutionException {
    final TestUser user = TestUser.random();
    users(extensionContext).add(user);
    userDbClient.create(user);
    return user;
  }

  @Override
  public void afterEach(ExtensionContext context) {
    final List<TestUser> users = users(context);
    for (int index = users.size() - 1; index >= 0; index--) {
      userDbClient.delete(users.get(index));
    }
    users.clear();
  }

  @SuppressWarnings("unchecked")
  private List<TestUser> users(ExtensionContext context) {
    final ExtensionContext.Store store = context.getStore(NAMESPACE);
    List<TestUser> users = store.get(USERS_KEY, List.class);
    if (users == null) {
      users = new ArrayList<>();
      store.put(USERS_KEY, users);
    }
    return users;
  }
}
