package entity;

import java.time.LocalDateTime;

/**
 * 操作日志实体，支持持久化到txt.
 */
@SuppressWarnings("unused")
public class OperationLogRecord {
  private String logId;
  private String username;
  private LocalDateTime operateTime;
  private String methodFullName;
  private String operationDesc;
  private String params;
  private String resultInfo;
  private String exceptionMsg;

  /**
   * 构造方法.
   */
  public OperationLogRecord() {
  }

  /**
   * 构造方法.
   *
   * @param logId          日志ID.
   * @param username       用户名.
   * @param operateTime    操作时间.
   * @param methodFullName 方法全名.
   * @param operationDesc  操作描述.
   * @param params         参数.
   * @param resultInfo     结果信息.
   * @param exceptionMsg   异常信息.
   **/
  public OperationLogRecord(String logId, String username, LocalDateTime operateTime,
                            String methodFullName, String operationDesc,
                            String params, String resultInfo, String exceptionMsg) {
    this.logId = logId;
    this.username = username;
    this.operateTime = operateTime;
    this.methodFullName = methodFullName;
    this.operationDesc = operationDesc;
    this.params = params;
    this.resultInfo = resultInfo;
    this.exceptionMsg = exceptionMsg;
  }

  // getter、setter
  public String getLogId() {
    return logId;
  }

  public void setLogId(String logId) {
    this.logId = logId;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public LocalDateTime getOperateTime() {
    return operateTime;
  }

  public void setOperateTime(LocalDateTime operateTime) {
    this.operateTime = operateTime;
  }

  public String getMethodFullName() {
    return methodFullName;
  }

  public void setMethodFullName(String methodFullName) {
    this.methodFullName = methodFullName;
  }

  public String getOperationDesc() {
    return operationDesc;
  }

  public void setOperationDesc(String operationDesc) {
    this.operationDesc = operationDesc;
  }

  public String getParams() {
    return params;
  }

  public void setParams(String params) {
    this.params = params;
  }

  public String getResultInfo() {
    return resultInfo;
  }

  public void setResultInfo(String resultInfo) {
    this.resultInfo = resultInfo;
  }

  public String getExceptionMsg() {
    return exceptionMsg;
  }

  public void setExceptionMsg(String exceptionMsg) {
    this.exceptionMsg = exceptionMsg;
  }

  @Override
  public String toString() {
    return "OperationLogRecord{"
        + "logId='" + logId + '\''
        + ", username='" + username + '\''
        + ", operateTime=" + operateTime
        + ", methodFullName='" + methodFullName + '\''
        + ", operationDesc='" + operationDesc + '\''
        + ", params='" + params + '\''
        + ", resultInfo='" + resultInfo + '\''
        + ", exceptionMsg='" + exceptionMsg + '\''
        + '}';
  }
}