package dao;

/**
 * 简单工厂类，用于获取DAO对象.
 */

public class DaoFactory {
  /**
   * @return UserDao实例.
   */

  public static UserDaoInterface getUserDao() {
    return UserDao.getInstance();
  }

  /**
   * @return ReserveRecordDao实例.
   */

  public static ReserveRecordDaoInterface getReserveRecordDao() {
    return ReserveRecordDao.getInstance();
  }

  /**
   * @return ResourceDao实例.
   */

  public static ResourceDaoInterface getResourceDao() {
    return ResourceDao.getInstance();
  }
}
