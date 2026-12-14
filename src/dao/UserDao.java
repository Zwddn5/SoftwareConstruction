package dao;

import entity.User;
import java.util.List;

public interface UserDao {
  List<User> findAll();
  void saveAll(List<User> list);
  void addAdmin();
}
