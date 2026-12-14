package controller;

import common.result.Result;
import dao.DaoFactory;
import dao.FileOperationLogDao;
import entity.OperationLogRecord;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 操作日志查询控制器.
 * 只负责读取查询日志，日志写入由LogAspect切面自动完成.
 */
public class LogController {

  private final FileOperationLogDao operationLogDao;

  /**
   * 构造方法.
   */
  public LogController() {
    this.operationLogDao = DaoFactory.getOperationLogDao();
  }

  /**
   * 查询全部操作日志，按操作时间【倒序】，最新日志排在最上面.
   *
   * @return Result包装日志集合.
   */
  public Result<List<OperationLogRecord>> queryAllLog() {
    List<OperationLogRecord> list = operationLogDao.findAll().stream()
        .sorted((a, b) -> b.getOperateTime().compareTo(a.getOperateTime()))
        .collect(Collectors.toList());
    return Result.success("查询全部操作日志成功", list);
  }

  /**
   * 根据用户名筛选该用户的全部操作日志，时间倒序.
   *
   * @param username 待筛选用户名.
   * @return Result包装该用户日志集合.
   */
  public Result<List<OperationLogRecord>> queryLogByUsername(String username) {
    List<OperationLogRecord> list = operationLogDao.findAll().stream()
        .filter(record -> record.getUsername().equals(username))
        .sorted((a, b) -> b.getOperateTime().compareTo(a.getOperateTime()))
        .collect(Collectors.toList());
    return Result.success("按用户名筛选日志成功", list);
  }
}
