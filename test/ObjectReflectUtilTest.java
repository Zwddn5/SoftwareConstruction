import utils.ObjectReflectUtil;
import entity.CampusResource;
import entity.User;
import enums.ResourceStatus;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

// 注意：JUnit 5 的 Assertions 静态导入
import static org.junit.jupiter.api.Assertions.*;

/**
 * 任务16：反射工具类单元测试 (JUnit 5)
 */
public class ObjectReflectUtilTest {

  /**
   * 验收标准2：objectToString 空对象处理
   */
  @Test
  public void testObjectToString_Null() {
    String result = ObjectReflectUtil.objectToString(null);
    assertEquals("", result, "空对象应返回空字符串");
  }

  /**
   * 验收标准2：objectToString 普通实体序列化
   */
  @Test
  public void testObjectToString_Entity() {
    User user = new User("admin", "123456", "admin", new Date());
    String result = ObjectReflectUtil.objectToString(user);

    // 断言包含关键字段信息
    assertTrue(result.contains("username=admin"), "字符串应包含用户名");
    assertTrue(result.contains("password=123456"), "字符串应包含密码");
    assertTrue(result.startsWith("User{"), "字符串应包含类名");
  }

  /**
   * 验收标准2：objectToString 集合和数组序列化 (对应 LogAspect 场景)
   */
  @Test
  public void testObjectToString_Collection() {
    // 测试数组 (模拟切面入参)
    Object[] args = new Object[]{"admin", 123, true};
    String argsStr = ObjectReflectUtil.objectToString(args);
    assertEquals("[admin, 123, true]", argsStr);

    // 测试 List (模拟 Result 里的 List 数据)
    CampusResource res = new CampusResource("R001", "一号会议室", "教室",
        ResourceStatus.AVAILABLE, "一楼", "大教室");
    List<CampusResource> list = Arrays.asList(res);
    String listStr = ObjectReflectUtil.objectToString(list);

    assertTrue(listStr.startsWith("["), "列表应被中括号包裹");
    assertTrue(listStr.contains("id=R001"), "列表内应包含实体字段");
    assertTrue(listStr.contains("status=AVAILABLE"), "列表内应包含枚举值");
  }

  /**
   * 验收标准4：isAllFieldNull 字段全空判断
   */
  @Test
  public void testIsAllFieldNull() {
    // 1. null 对象
    assertTrue(ObjectReflectUtil.isAllFieldNull(null), "null应返回true");

    // 2. 空实体
    User emptyUser = new User();
    assertTrue(ObjectReflectUtil.isAllFieldNull(emptyUser), "空对象应返回true");

    // 3. 有值实体
    User user = new User();
    user.setUsername("test");
    assertFalse(ObjectReflectUtil.isAllFieldNull(user), "有值时应返回false");
  }

  /**
   * 验收标准3：copyProperties 属性拷贝
   */
  @Test
  public void testCopyProperties() {
    // 准备源数据
    User source = new User();
    source.setUsername("testUser");
    source.setPassword("123456");

    // 执行拷贝到 DTO
    TargetUserDto target = ObjectReflectUtil.copyProperties(source, TargetUserDto.class);

    assertNotNull(target, "拷贝结果不能为null");

    // 1. 验证同名且类型一致的字段 (username)
    assertEquals("testUser", target.getUsername(), "同名同类型字段应拷贝成功");

    // 2. 验证同名但类型不匹配的字段 (password: 源是String，目标是Integer)
    assertNull(target.getPassword(), "类型不匹配的字段应跳过并保持默认值");
  }

  /**
   * 测试用的内部 DTO 类，故意制造类型不匹配。
   */
  static class TargetUserDto {
    private String username;
    private Integer password; // 类型故意与源对象(String)不匹配

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Integer getPassword() { return password; }
    public void setPassword(Integer password) { this.password = password; }
  }
}
