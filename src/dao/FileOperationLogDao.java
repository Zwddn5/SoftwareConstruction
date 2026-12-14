package dao;

import entity.OperationLogRecord;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import utils.FileUtil;

/**
 * 操作日志数据访问对象类.
 */
public class FileOperationLogDao {
  private static final FileOperationLogDao INSTANCE = new FileOperationLogDao();
  private final List<OperationLogRecord> logList;

  private FileOperationLogDao() {
    logList = new CopyOnWriteArrayList<>(FileUtil.loadOperationLog());
  }

  public static FileOperationLogDao getInstance() {
    return INSTANCE;
  }

  /**
   * 获取所有操作日志记录.
   *
   * @return 返回所有操作日志记录.
   */
  public List<OperationLogRecord> findAll() {
    return logList;
  }

  /**
   * 保存所有操作日志记录.
   *
   * @param list 操作日志记录列表.
   */
  public void saveAll(List<OperationLogRecord> list) {
    FileUtil.saveOperationLog(list);
  }

  /**
   * 追加单条日志记录.
   *
   * @param record 单条日志记录.
   */
  public void append(OperationLogRecord record) {
    FileUtil.appendOperationLog(record);
    logList.add(record);
  }
}
