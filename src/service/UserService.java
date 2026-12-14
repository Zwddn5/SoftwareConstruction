package service;

import common.annotation.OperationLog;
import common.exception.ParamEmptyException;
import common.exception.PasswordWrongException;
import common.exception.UserExistException;
import common.exception.UserNotFoundException;
import common.result.Result;
import dao.DaoFactory;
import dao.UserDao;
import entity.User;
import java.util.Date;
import java.util.List;

/**
 * 用户服务层.
 */

@SuppressWarnings("unused")
public class UserService {
  private static final UserService INSTANCE = new UserService();
  private final UserDao userDao;

  /**
   * 构造方法.
   */

  private UserService() {
    this.userDao = DaoFactory.getUserDao();
  }

  /**
   * 获取服务实例.
   *
   * @return 服务实例.
   */
  public static UserService getInstance() {
    return INSTANCE;
  }

  /**
   * 用户登录.
   *
   * @param inputName 用户名.
   * @param inputPwd  密码.
   * @return 返回result包装的用户对象.
   */
  @OperationLog("用户登录")
  public Result<User> doLogin(String inputName, String inputPwd) {
    if (inputName.isBlank()) {
      throw new ParamEmptyException("用户名不能为空");
    }
    List<User> userList = userDao.findAll();
    User targetUser = null;
    for (User u : userList) {
      if (u.getUsername().equals(inputName)) {
        targetUser = u;
        break;
      }
    }

    // 情况1：用户名不存在，直接结束登录
    if (targetUser == null) {
      throw new UserNotFoundException("用户名不存在");
    }

    // 情况2：密码为空
    if (inputPwd.isBlank()) {
      throw new ParamEmptyException("密码不能为空");
    }
    if (!targetUser.getPassword().equals(inputPwd)) {
      throw new PasswordWrongException("密码错误！登录失败");
    }
    return Result.success("登录成功", targetUser);
  }

  /**
   * 用户注册.
   *
   * @param newUser 新用户名.
   * @param newPwd  新密码.
   * @return 返回result.
   */
  @OperationLog("用户注册")
  public Result<Void> doRegister(String newUser, String newPwd) {
    if (newUser.isBlank()) {
      throw new ParamEmptyException("用户名不能为空");
    }
    if ("admin".equals(newUser)) {
      throw new UserExistException("管理员账号不可以注册");
    }
    List<User> userList = userDao.findAll();
    for (User user : userList) {
      if (user.getUsername().equals(newUser)) {
        throw new UserExistException("用户名已存在，请重新注册");
      }
    }
    if (newPwd == null || newPwd.length() < 6) {
      throw new ParamEmptyException("密码不能为空且长度不能小于6位");
    }
    User user = new User();
    user.setUsername(newUser);
    user.setPassword(newPwd);
    user.setRole("student");
    user.setRegisterTime(new Date());
    userList.add(user);
    userDao.saveAll(userList);
    return Result.success("注册成功");
  }
}
