package dao;

import java.util.List;
import entity.User;

public interface UserDaoInterface {
  List<User> findAll();
  void saveAll(List<User> userList);
}
