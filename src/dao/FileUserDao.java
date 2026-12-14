package dao;

import entity.User;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import utils.FileUtil;

/**
 * 用户数据访问对象.
 */

public class FileUserDao implements UserDao {
  // 内存集合
  private final List<User> userList;
  private static final FileUserDao INSTANCE = new FileUserDao();

  /**
   * 构造方法.
   */

  private FileUserDao() {
    userList = new CopyOnWriteArrayList<>(FileUtil.loadUsers());
    // 和原来SystemMain逻辑保持一致：没有用户就插入默认admin
    addAdmin();
  }

  /**
   * 获取UserDao实例.
   *
   * @return UserDao实例.
   */

  public static FileUserDao getInstance() {
    return INSTANCE;
  }

  /**
   * 默认管理员.
   */
  @Override
  public void addAdmin() {
    if (userList.isEmpty()) {
      User admin = new User();
      admin.setUsername("admin");
      admin.setPassword("123456");
      admin.setRole("admin");
      admin.setRegisterTime(new Date());
      userList.add(admin);
      FileUtil.saveUsers(userList);
    }
  }

  /**
   * 获取所有用户.
   *
   * @return 用户列表.
   */
  @Override
  public List<User> findAll() {
    return userList;
  }

  /**
   * 保存全部用户.
   *
   * @param list 用户列表.
   */
  @Override
  public void saveAll(List<User> list) {
    FileUtil.saveUsers(list);
  }
}

