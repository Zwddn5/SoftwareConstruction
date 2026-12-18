package controller;

import common.aspect.LogAspect;
import common.result.Result;
import entity.User;
import service.UserService;
import utils.ObjectReflectUtil;

/**
 * 用户控制器，负责接收视图层参数、做简单校验、调用用户服务.
 */
@SuppressWarnings({"unchecked", "unused"})
public class UserController {
  private final UserService userService;
  private final LogAspect logAspect;

  /**
   * 构造方法.
   */
  public UserController() {
    this.userService = UserService.getInstance();
    this.logAspect = LogAspect.getInstance();

  }

  /**
   * 登录.
   *
   * @param username 用户名
   * @param password 密码
   * @return 登录结果
   */
  public Result<User> login(String username, String password) {
    // 使用反射工具类校验传入的参数对象是否全空
    User tempLogin = new User();
    tempLogin.setUsername(username);
    tempLogin.setPassword(password);
    if (ObjectReflectUtil.isAllFieldNull(tempLogin)) {
      return Result.fail("用户名和密码不能全部为空");
    }

    if (username == null || username.isBlank()) {
      return Result.fail("用户名不能为空");
    }
    if (password == null || password.isBlank()) {
      return Result.fail("密码不能为空");
    }
    try {
      Object obj = logAspect.invoke(
          userService,
          "doLogin",
          new Class[] {String.class, String.class},
          new Object[] {username, password},
          username
      );
      return (Result<User>) obj;
    } catch (Exception e) {
      // bug修复，反射调用会把业务异常包进 InvocationTargetException，getMessage() 返回 null
      // 真正的消息在最内层 cause 里，必须取最内层 cause 的真实消息
      Throwable real = e.getCause() != null ? e.getCause() : e;
      return Result.fail(real.getMessage());
    }
  }

  /**
   * 注册.
   *
   * @param username 用户名
   * @param password 密码
   * @return 注册结果
   */
  public Result<Void> register(String username, String password) {
    if (username == null || username.isBlank()) {
      return Result.fail("用户名不能为空");
    }
    if (password == null || password.isBlank()) {
      return Result.fail("密码不能为空");
    }
    try {
      Object obj = logAspect.invoke(
          userService,
          "doRegister",
          new Class[] {String.class, String.class},
          new Object[] {username, password},
          username
      );
      return (Result<Void>) obj;
    } catch (Exception e) {
      Throwable real = e.getCause() != null ? e.getCause() : e;
      return Result.fail(real.getMessage());
    }
  }

  /**
   * 判断是否为管理员（视图路由用，避免 View 里写业务判断）.
   */
  public boolean isAdmin(User user) {
    return user != null && "admin".equals(user.getRole());
  }
}
