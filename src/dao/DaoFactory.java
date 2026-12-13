package dao;

/**
 * DAO工厂类，获取各DAO单例实例.
 */
public class DaoFactory {

  /**
   * 获取用户DAO.
   */
  public static UserDao getUserDao() {
    return UserDao.getInstance();
  }

  /**
   * 获取资源DAO.
   */
  public static ResourceDao getResourceDao() {
    return ResourceDao.getInstance();
  }

  /**
   * 获取预约记录DAO.
   */
  public static ReserveRecordDao getReserveRecordDao() {
    return ReserveRecordDao.getInstance();
  }

  /**
   * 【任务15新增】获取操作日志DAO.
   */
  public static OperationLogDao getOperationLogDao() {
    return OperationLogDao.getInstance();
  }
}
