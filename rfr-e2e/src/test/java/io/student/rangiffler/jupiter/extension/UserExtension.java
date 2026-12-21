package io.student.rangiffler.jupiter.extension;

import io.student.rangiffler.data.UserFixture;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.model.TestUser;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.lang.reflect.Parameter;

public class UserExtension implements BeforeEachCallback, ParameterResolver {

  private static final ExtensionContext.Namespace NAMESPACE =
      ExtensionContext.Namespace.create(UserExtension.class);

  @Override
  public void beforeEach(ExtensionContext context) {
    final Parameter[] parameters = context.getRequiredTestMethod().getParameters();
    for (int index = 0; index < parameters.length; index++) {
      if (parameters[index].isAnnotationPresent(User.class)) {
        UserFixture fixture = new UserFixture(TestUser.random());
        context.getStore(NAMESPACE).put(key(index), fixture);
        fixture.create();
      }
    }
  }

  @Override
  public boolean supportsParameter(ParameterContext parameterContext,
                                   ExtensionContext extensionContext) throws ParameterResolutionException {
    return parameterContext.isAnnotated(User.class)
        && TestUser.class.isAssignableFrom(parameterContext.getParameter().getType())
        && extensionContext.getTestMethod()
        .filter(parameterContext.getDeclaringExecutable()::equals)
        .isPresent();
  }

  @Override
  public Object resolveParameter(ParameterContext parameterContext,
                                 ExtensionContext extensionContext) throws ParameterResolutionException {
    final UserFixture fixture = extensionContext.getStore(NAMESPACE)
        .get(key(parameterContext.getIndex()), UserFixture.class);
    if (fixture == null) {
      throw new ParameterResolutionException(
          "User fixture was not created for parameter " + parameterContext.getIndex());
    }
    return fixture.user();
  }

  private static String key(int parameterIndex) {
    return "user-" + parameterIndex;
  }
}
