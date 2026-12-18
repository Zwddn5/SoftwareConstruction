package dao;

import entity.ReserveRecord;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import utils.FileUtil;

/**
 * 预约资源记录数据访问对象.
 */

public class FileReserveRecordDao implements ReserveRecordDao {
  // bug修复:真正的单例：原先 getInstance() 每次 new，导致内存副本各自独立
  private static final FileReserveRecordDao INSTANCE = new FileReserveRecordDao();

  private final List<ReserveRecord> reserveRecordList;

  /**
   * 构造方法.
   */
  private FileReserveRecordDao() {
    reserveRecordList = new CopyOnWriteArrayList<>(FileUtil.loadReserveRecords());
  }

  /**
   * 获取ReserveRecordDao实例.
   *
   * @return ReserveRecordDao实例.
   */
  public static FileReserveRecordDao getInstance() {
    return INSTANCE;
  }

  /**
   * 获取所有预约资源记录.
   *
   * @return 预约资源记录列表.
   */
  @Override
  public List<ReserveRecord> findAll() {
    return reserveRecordList;
  }

  /**
   * 保存所有预约资源记录.
   *
   * @param list 预约资源记录列表.
   */
  @Override
  public void saveAll(List<ReserveRecord> list) {
    FileUtil.saveReserveRecords(list);
  }
}

