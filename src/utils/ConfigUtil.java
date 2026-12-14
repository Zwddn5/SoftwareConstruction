package utils;

import java.io.InputStream;
import java.util.Properties;

public class ConfigUtil {
  private static final Properties PROPERTIES = new Properties();

  static {
    try (InputStream is = ConfigUtil.class.getClassLoader().getResourceAsStream("application.properties")) {
      if (is != null) {
        PROPERTIES.load(is);
      }
    } catch (Exception e) {
      System.err.println("配置文件读取失败，默认使用文件存储");
    }
  }

  public static String getStorageType() {
    String type = PROPERTIES.getProperty("storageType", "file").trim().toLowerCase();
    // 容错：只能选 file 或 db，写错了也降级为 file
    if (!"db".equals(type) && !"file".equals(type)) {
      System.out.println("非法的storageType配置，自动降级为 file");
      return "file";
    }
    return type;
  }

  public static String getProperty(String key) {
    return PROPERTIES.getProperty(key);
  }
}
