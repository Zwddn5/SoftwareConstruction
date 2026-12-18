package common.aspect;

import common.annotation.OperationLog;
import dao.DaoFactory;
import dao.FileOperationLogDao;
import entity.OperationLogRecord;
import utils.ObjectReflectUtil;
import utils.ThreadPoolUtil;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.UUID;

public class LogAspect {
  private static final LogAspect INSTANCE = new LogAspect();
  private final FileOperationLogDao logDao = DaoFactory.getOperationLogDao();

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
    String fullMethodName = target.getClass().getName() + "." + methodName;

    OperationLogRecord logRecord = new OperationLogRecord();
    logRecord.setLogId(logId);
    logRecord.setUsername(username);
    logRecord.setOperateTime(LocalDateTime.now());
    logRecord.setMethodFullName(fullMethodName);
    // bug修复:登录/注册入参含明文密码，写入日志前脱敏第二个参数
    Object[] logArgs = args == null ? null : args.clone();
    if (logArgs != null && logArgs.length >= 2
        && ("doLogin".equals(methodName) || "doRegister".equals(methodName))) {
      logArgs[1] = "******";
    }
    logRecord.setParams(ObjectReflectUtil.objectToString(logArgs));

    Object businessResult;
    try {
      Method targetMethod = target.getClass().getMethod(methodName, paramTypes);
      OperationLog anno = targetMethod.getAnnotation(OperationLog.class);

      if (anno == null) {
        return targetMethod.invoke(target, args);
      }
      logRecord.setOperationDesc(anno.value());

      businessResult = targetMethod.invoke(target, args);
      logRecord.setResultInfo(ObjectReflectUtil.objectToString(businessResult));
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
    ThreadPoolUtil.execute(() ->{
        try {
          logDao.append(record);
        } catch (Exception e) {
          System.out.println("保存日志失败：" + e.getMessage());
        }
    });
  }
}
