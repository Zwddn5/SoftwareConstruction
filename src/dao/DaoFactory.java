package dao;

/**
 * DAO工厂类，获取各DAO单例实例.
 */
public class DaoFactory {

  private static final String STORAGE_TYPE = utils.ConfigUtil.getStorageType();

  public static UserDao getUserDao() {
    if ("db".equals(STORAGE_TYPE)) {
      try {
        return new DBUserDao(); // 数据库实现
      } catch (Exception e) {
        System.err.println("【容错】数据库连接失败，自动降级为文件存储：" + e.getMessage());
        return FileUserDao.getInstance();
      }
    }
    return FileUserDao.getInstance();
  }

  public static ResourceDao getResourceDao() {
    if ("db".equals(STORAGE_TYPE)) {
      try {
        return new DBResourceDao();
      } catch (Exception e) {
        System.err.println("【容错】数据库连接失败，自动降级为文件存储：" + e.getMessage());
        return FileResourceDao.getInstance();
      }
    }
    return FileResourceDao.getInstance();
  }

  public static ReserveRecordDao getReserveRecordDao() {
    if ("db".equals(STORAGE_TYPE)) {
      try {
        return new DBReserveRecordDao();
      } catch (Exception e) {
        System.err.println("【容错】数据库连接失败，自动降级为文件存储：" + e.getMessage());
        return FileReserveRecordDao.getInstance();
      }
    }
    return FileReserveRecordDao.getInstance();
  }

  /**
   * 【任务15新增】获取操作日志DAO.
   */
  public static FileOperationLogDao getOperationLogDao() {
    return FileOperationLogDao.getInstance();
  }
}
