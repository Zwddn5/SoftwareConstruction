package dao;

import entity.User;
import java.util.List;

public class DBUserDao implements UserDao {
  public DBUserDao() {
    // 模拟加载驱动或获取连接，如果没引入jar包或者配置错误，这里会抛异常，触发工厂降级
    // Class.forName(ConfigUtil.getProperty("db.driver"));
    throw new RuntimeException("暂未引入MySQL驱动或数据库未连接");
  }

  @Override
  public List<User> findAll() {
    throw new UnsupportedOperationException("DB暂未实现");
  }

  @Override
  public void saveAll(List<User> list) {
    throw new UnsupportedOperationException("DB暂未实现");
  }

  @Override
  public void addAdmin() {
    throw new UnsupportedOperationException("DB暂未实现");
  }
}