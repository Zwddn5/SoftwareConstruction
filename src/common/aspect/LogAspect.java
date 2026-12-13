package common.aspect;

import common.annotation.OperationLog;
import common.result.Result;
import dao.DaoFactory;
import dao.OperationLogDao;
import entity.OperationLogRecord;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

public class LogAspect {
  private static final LogAspect INSTANCE = new LogAspect();
  private final OperationLogDao logDao = DaoFactory.getOperationLogDao();

  private LogAspect() {}
  public static LogAspect getInstance() {
    return INSTANCE;
  }

  public Object invoke(Object target,
                       String methodName,
                       Class<?>[] paramTypes,
                       Object[] args,
                       String username) throws Exception {

    // 基础信息预先准备
    String logId = UUID.randomUUID().toString().substring(0, 12);
    String paramsStr = Arrays.toString(args);
    String fullMethodName = target.getClass().getName() + "." + methodName;
    OperationLogRecord logRecord = new OperationLogRecord();
    logRecord.setLogId(logId);
    logRecord.setUsername(username);
    logRecord.setOperateTime(LocalDateTime.now());
    logRecord.setMethodFullName(fullMethodName);
    logRecord.setParams(paramsStr);

    Object businessResult = null; // 提到try外面
    try {
      Method targetMethod = target.getClass().getMethod(methodName, paramTypes);
      OperationLog anno = targetMethod.getAnnotation(OperationLog.class);

      if (anno == null) {
        return targetMethod.invoke(target, args);
      }
      logRecord.setOperationDesc(anno.value());

      businessResult = targetMethod.invoke(target, args);
      logRecord.setResultInfo(businessResult.toString());
      logRecord.setExceptionMsg(null);

    } catch (Exception e) {
      logRecord.setResultInfo(null);
      Throwable realEx = e.getCause() != null ? e.getCause() : e;
      logRecord.setExceptionMsg(realEx.getMessage());
      saveLog(logRecord);
      throw e;
    }
    saveLog(logRecord);
    return businessResult;// 重点：返回业务本身的结果，不是字符串
  }

  private void saveLog(OperationLogRecord record) {
    logDao.append(record);
  }
}
