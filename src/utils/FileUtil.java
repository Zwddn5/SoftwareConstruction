package utils;

import entity.CampusResource;
import entity.OperationLogRecord;
import entity.ReserveRecord;
import entity.User;
import enums.ReserveStatus;
import enums.ResourceStatus;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * V1.3 文件工具类，用户数据持久化.
 * 职责：自动创建user.txt，读取用户集合，写入用户集合；try‑with‑resources管理流.
 */
public class FileUtil {

  // 存放用户数据的文件，不存在自动创建
  private static final String USER_FILE = "users.txt";
  // 日期时间格式化器
  private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy‑MM‑dd HH:mm:ss");

  /**
   * 初始化文件，不存在就新建文件.
   */

  public static void initUserFile() {
    File file = new File(USER_FILE);
    if (!file.exists()) {
      try {
        boolean created = file.createNewFile();
        if (created) {
          System.out.println("用户文件初始化成功");
        }
      } catch (IOException e) {
        throw new RuntimeException("创建用户文件失败：" + e.getMessage(), e);
      }
    }
  }

  /**
   * 从磁盘user.txt读取全部用户，解析为List<entity.User>.
   *
   * @return 用户集合.
   */

  public static List<User> loadUsers() {
    initUserFile();
    List<User> userList = new ArrayList<>();
    try (BufferedReader br = Files.newBufferedReader(Paths.get(USER_FILE))) {
      String line;
      while ((line = br.readLine()) != null) {
        if (line.isBlank()) {
          continue;
        }
        String[] parts = line.split(",");
        if (parts.length != 4) {
          continue;
        }
        String username = parts[0];
        String password = parts[1];
        String role = parts[2];
        Date registerTime;
        try {
          registerTime = SDF.parse(parts[3]);
        } catch (ParseException e) {
          continue;
        }
        User user = new User(username, password, role, registerTime);
        userList.add(user);
      }
    } catch (IOException e) {
      throw new RuntimeException("读取用户文件失败：" + e.getMessage(), e);
    }
    return userList;
  }

  private static final Object USER_LOCK = new Object();
  /**
   * 将全部用户集合覆盖写入user.txt.
   *
   * @param userList 用户列表.
   */
  public static void saveUsers(List<User> userList) {
    initUserFile();
    synchronized (USER_LOCK) {
      try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(USER_FILE),
          StandardCharsets.UTF_8)) {
        for (User u : userList) {
          String line = String.format("%s,%s,%s,%s",
              u.getUsername(),
              u.getPassword(),
              u.getRole(),
              SDF.format(u.getRegisterTime()));
          bw.write(line);
          bw.newLine();
        }
      } catch (IOException e) {
        throw new RuntimeException("写入用户文件失败：" + e.getMessage(), e);
      }
    }
  }

  // 存放资源的文件，不存在自动创建
  private static final String RESOURCE_FILE = "resources.txt";

  /**
   * 初始化资源文件，不存在就新建文件.
   */
  public static void initResourceFile() {
    File file = new File(RESOURCE_FILE);
    if (!file.exists()) {
      try {
        boolean created = file.createNewFile();
        if (created) {
          System.out.println("资源文件初始化成功");
        }
      } catch (IOException e) {
        throw new RuntimeException("创建资源文件失败：" + e.getMessage(), e);
      }
    }
  }

  /**
   * 从磁盘resource.txt读取全部资源，解析为List<CampusResource>.
   *
   * @return 资源集合.
   */

  public static List<CampusResource> loadResources() {
    initResourceFile();
    List<CampusResource> resourceList = new ArrayList<>();
    try (BufferedReader br = Files.newBufferedReader(Paths.get(RESOURCE_FILE),
        StandardCharsets.UTF_8)) {
      String line;
      while ((line = br.readLine()) != null) {
        if (line.isBlank()) {
          continue;
        }
        String[] parts = line.split(",");
        if (parts.length != 6) {
          continue;
        }
        String id = parts[0];
        String name = parts[1];
        String type = parts[2];
        // 字符串转为枚举
        ResourceStatus status;
        try {
          status = ResourceStatus.valueOf(parts[3]);
        } catch (IllegalArgumentException e) {
          continue;
        }
        String location = parts[4];
        String desc = parts[5];
        CampusResource res = new CampusResource(id, name, type, status, location, desc);
        resourceList.add(res);
      }
    } catch (IOException e) {
      throw new RuntimeException("读取资源文件失败：" + e.getMessage(), e);
    }
    return resourceList;
  }

  private static final Object RESOURCE_LOCK = new Object();
  /**
   * 将资源集合覆盖写入resource.txt.
   *
   * @param resourceList 资源列表.
   */
  public static void saveResources(List<CampusResource> resourceList) {
    initResourceFile();
    synchronized (RESOURCE_LOCK) {
      try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(RESOURCE_FILE),
          StandardCharsets.UTF_8)) {
        for (CampusResource r : resourceList) {
          String line = String.format("%s,%s,%s,%s,%s,%s",
              r.getId(),
              r.getName(),
              r.getType(),
              r.getStatus().name(),
              r.getLocation(),
              r.getDescription()
          );
          bw.write(line);
          bw.newLine();
        }
      } catch (IOException e) {
        throw new RuntimeException("写入资源文件失败：" + e.getMessage(), e);
      }
    }
  }

  // 存放预约记录的文件，不存在自动创建
  private static final String RESERVE_FILE = "reserve.txt";
  // 日期时间格式化器
  private static final DateTimeFormatter DATE_TIME_FORMATTER
      = DateTimeFormatter.ofPattern("yyyy‑MM‑dd HH:mm:ss");

  /**
   * 初始化预约记录文件，不存在就新建文件.
   */

  public static void initReserveFile() {
    File file = new File(RESERVE_FILE);
    if (!file.exists()) {
      try {
        boolean created = file.createNewFile();
        if (created) {
          System.out.println("预约记录文件初始化成功");
        }
      } catch (IOException e) {
        throw new RuntimeException("创建预约记录文件失败：" + e.getMessage(), e);
      }
    }
  }

  /**
   * 读取预约记录文件.
   *
   * @return 预约记录列表.
   */

  public static List<ReserveRecord> loadReserveRecords() {
    initReserveFile();
    List<ReserveRecord> list = new ArrayList<>();
    try (BufferedReader br = Files.newBufferedReader(Paths.get(RESERVE_FILE),
        StandardCharsets.UTF_8)) {
      String line;
      while ((line = br.readLine()) != null) {
        if (line.isBlank()) {
          continue;
        }
        String[] parts = line.split(",");
        if (parts.length != 10) {
          continue;
        }
        ReserveRecord record = new ReserveRecord();
        record.setRecordId(parts[0]);
        record.setResourceId(parts[1]);
        record.setApplicantUsername(parts[2]);
        record.setApplyTime(LocalDateTime.parse(parts[3], DATE_TIME_FORMATTER));
        record.setReserveStartTime(LocalDateTime.parse(parts[4], DATE_TIME_FORMATTER));
        record.setReserveEndTime(LocalDateTime.parse(parts[5], DATE_TIME_FORMATTER));
        record.setStatus(ReserveStatus.valueOf(parts[6]));
        record.setRemark(parts[7]);
        // 处理rejectReason NULL标记
        if (!"NULL".equals(parts[8])) {
          record.setRejectReason(parts[8]);
        } else {
          record.setRejectReason(null);
        }
        // 处理auditTime NULL标记
        if (!"NULL".equals(parts[9])) {
          record.setAuditTime(LocalDateTime.parse(parts[9], DATE_TIME_FORMATTER));
        } else {
          record.setAuditTime(null);
        }
        list.add(record);
      }
    } catch (Exception e) {
      throw new RuntimeException("读取预约记录文件失败：" + e.getMessage(), e);
    }
    return list;
  }

  private static final Object RESERVE_LOCK = new Object();
  /**
   * 将预约记录集合覆盖写入文件.
   *
   * @param list 预约记录列表.
   */
  public static void saveReserveRecords(List<ReserveRecord> list) {
    initReserveFile();
    synchronized (RESERVE_LOCK) {
      try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(RESERVE_FILE),
          StandardCharsets.UTF_8)) {
        for (ReserveRecord r : list) {
          String auditTimeStr = r.getAuditTime()
              == null ? "NULL" : r.getAuditTime().format(DATE_TIME_FORMATTER);
          String rejectReasonStr = r.getRejectReason()
              == null ? "NULL" : r.getRejectReason();

          String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
              r.getRecordId(),
              r.getResourceId(),
              r.getApplicantUsername(),
              r.getApplyTime().format(DATE_TIME_FORMATTER),
              r.getReserveStartTime().format(DATE_TIME_FORMATTER),
              r.getReserveEndTime().format(DATE_TIME_FORMATTER),
              r.getStatus().name(),
              r.getRemark(),
              rejectReasonStr,
              auditTimeStr
          );
          bw.write(line);
          bw.newLine();
        }
      } catch (IOException e) {
        throw new RuntimeException("写入预约记录文件失败：" + e.getMessage(), e);
      }
    }
  }

  // 操作日志文件，不存在自动创建
  private static final String LOG_FILE = "log.txt";

  /**
   * 初始化操作日志文件，不存在就新建文件.
   */
  public static void initOperationLogFile() {
    File file = new File(LOG_FILE);
    if (!file.exists()) {
      try {
        boolean created = file.createNewFile();
        if (created) {
          System.out.println("操作日志文件初始化成功");
        }
      } catch (IOException e) {
        throw new RuntimeException("创建操作日志文件失败：" + e.getMessage(), e);
      }
    }
  }

  /**
   * 启动加载历史日志.
   */
  public static List<OperationLogRecord> loadOperationLog() {
    initOperationLogFile();
    List<OperationLogRecord> logList = new ArrayList<>();
    try (BufferedReader br = Files.newBufferedReader(Paths.get(LOG_FILE),
        StandardCharsets.UTF_8)) {
      String line;
      int lineNo = 0;
      while ((line = br.readLine()) != null) {
        lineNo++;
        if (line.isBlank()) {
          continue;
        }
        // limit = -1：保留末尾空串（exceptionMsg 为空的行不再被丢弃）
        // split默认会丢弃末尾的空字符串元素
        String[] arr = line.split("\\|", -1);
        if (arr.length != 8) {
          System.err.println("跳过格式不正确的日志行 " + lineNo);
          continue;
        }
        try {
          OperationLogRecord log = new OperationLogRecord();
          log.setLogId(unescapeField(arr[0]));
          log.setUsername(unescapeField(arr[1]));
          log.setOperateTime("NULL".equals(arr[2])
              ? null : LocalDateTime.parse(arr[2], DATE_TIME_FORMATTER));
          log.setMethodFullName(unescapeField(arr[3]));
          log.setOperationDesc(unescapeField(arr[4]));
          log.setParams(unescapeField(arr[5]));
          log.setResultInfo(unescapeField(arr[6]));
          String ex = unescapeField(arr[7]);
          log.setExceptionMsg(ex.isEmpty() ? null : ex);
          logList.add(log);
        } catch (Exception e) {
          // 单行失败只跳过该行，绝不中断整个文件，防止后续 saveAll 覆盖丢数据
          System.err.println("跳过无法解析的日志行 " + lineNo + "：" + e.getMessage());
        }
      }
    } catch (Exception e) {
      System.err.println("日志文件读取异常：" + e.getMessage());
    }
    return logList;
  }

  /**
   * 覆盖写入全部操作日志集合（和saveUsers / saveResources范式完全一致）.
   *
   * <p>格式：字段之间用 '|' 分隔，一行一条记录；字段内部的
   *'\'、'|'、'\r'、'\n' 会被转义，null 字段写为空串，
   *因此读回时 split("\\|", -1) 恒为 8 个元素。</p>
   *
   * @param logList 完整日志列表.
   */
  public static void saveOperationLog(List<OperationLogRecord> logList) {
    initOperationLogFile();
    try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(LOG_FILE),
        StandardCharsets.UTF_8)) {
      for (OperationLogRecord log : logList) {
        if (log == null) {
          continue;
        }
        String operTimeStr = log.getOperateTime() == null
            ? "NULL" : log.getOperateTime().format(DATE_TIME_FORMATTER);
        String line = String.join("|",
            escapeField(log.getLogId()),
            escapeField(log.getUsername()),
            operTimeStr,
            escapeField(log.getMethodFullName()),
            escapeField(log.getOperationDesc()),
            escapeField(log.getParams()),
            escapeField(log.getResultInfo()),
            escapeField(log.getExceptionMsg())
        );
        bw.write(line);
        bw.newLine();
      }
    } catch (IOException e) {
      throw new RuntimeException("写入操作日志文件失败：" + e.getMessage(), e);
    }
  }

  /**
   * 转义单个日志字段，避免字段内容破坏「一行一条、'|' 分隔」的文件结构.
   * null 统一写为空串，保证字段数固定为 8.
   *
   * @param value 原始字段值.
   * @return 可安全写入文件的字符串，永不为 null.
   */
  private static String escapeField(String value) {
    if (value == null) {
      return "";
    }
    StringBuilder sb = new StringBuilder(value.length() + 8);
    for (int i = 0; i < value.length(); i++) {
      char c = value.charAt(i);
      switch (c) {
        case '\\':
          sb.append("\\\\");
          break;
        case '|':
          sb.append("\\|");
          break;
        case '\r':
          sb.append("\\r");
          break;
        case '\n':
          sb.append("\\n");
          break;
        default:
          sb.append(c);
      }
    }
    return sb.toString();
  }

  /**
   * 还原 escapeField 的转义结果.
   *
   * @param value 文件中的字段原文.
   * @return 还原后的字段值.
   */
  private static String unescapeField(String value) {
    if (value == null || value.isEmpty()) {
      return value == null ? "" : value;
    }
    StringBuilder sb = new StringBuilder(value.length());
    for (int i = 0; i < value.length(); i++) {
      char c = value.charAt(i);
      if (c == '\\' && i + 1 < value.length()) {
        char next = value.charAt(++i);
        switch (next) {
          case '\\':
            sb.append('\\');
            break;
          case '|':
            sb.append('|');
            break;
          case 'r':
            sb.append('\r');
            break;
          case 'n':
            sb.append('\n');
            break;
          default:
            // 未知转义序列原样保留
            sb.append('\\').append(next);
        }
      } else {
        sb.append(c);
      }
    }
    return sb.toString();
  }

  private static final Object LOG_LOCK = new Object();

  /**
   * 追加方法.
   *
   * @param log 单条日志记录
   */
  public static void appendOperationLog(OperationLogRecord log) {
    if (log == null) {
      return;
    }
    initOperationLogFile();
    synchronized (LOG_LOCK) {
      try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(LOG_FILE),
          StandardCharsets.UTF_8,
          StandardOpenOption.CREATE,
          StandardOpenOption.APPEND)) {
        bw.write(formatLogLine(log));
        bw.newLine();
      } catch (IOException e) {
        throw new RuntimeException("追加操作日志失败：" + e.getMessage(), e);
      }
    }
  }

  /**
   * 把一条 OperationLogRecord 对象，序列化成 log.txt 里的一行字符串（不含换行符本身）.
   *
   * @param log 单条日志记录.
   * @return 序列化后的字符串.
   */
  private static String formatLogLine(OperationLogRecord log) {
    String operTimeStr = log.getOperateTime() == null
        ? "NULL" : log.getOperateTime().format(DATE_TIME_FORMATTER);
    return String.join("|",
        escapeField(log.getLogId()),
        escapeField(log.getUsername()),
        operTimeStr,
        escapeField(log.getMethodFullName()),
        escapeField(log.getOperationDesc()),
        escapeField(log.getParams()),
        escapeField(log.getResultInfo()),
        escapeField(log.getExceptionMsg()));
  }
}
