package view;

import common.exception.BusinessException;
import common.result.Result;
import controller.LogController;
import controller.ReserveController;
import controller.ResourceController;
import entity.*;
import enums.ReserveStatus;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * 管理员登录之后的界面.
 */

@SuppressWarnings("JavaPrintToLogpoint")
public class AdminView {
  private final ResourceController resourceController;
  private final ReserveController reserveController;
  private final LogController logController;

  /**
   * 构造方法.
   *
   * @param resourceController 资源控制器对象，用来操作资源.
   * @param reserveController  预约控制器对象，用来操作预约记录.
   */

  // 构造注入service
  public AdminView(ResourceController resourceController, ReserveController reserveController,
                   LogController logController) {
    this.resourceController = resourceController;
    this.reserveController = reserveController;
    this.logController = logController;
  }

  /**
   * 显示管理员菜单，处理管理员选项.
   *
   * @param scanner    用于从控制台读取用户输入的Scanner对象.
   * @param loginAdmin 当前登录的管理员用户.
   */

  public void showMenu(Scanner scanner, User loginAdmin) {
    boolean run = true;
    while (run) {
      showAdminMenu();
      int opt;
      try {
        opt = scanner.nextInt();
      } catch (Exception e) {
        scanner.nextLine();
        System.out.println("请输入数字");
        continue;
      }
      try {
        switch (opt) {
          case 1:
            addResource(scanner, loginAdmin);
            break;
          case 2:
            queryAllSource(loginAdmin);
            break;
          case 3:
            modifySource(scanner, loginAdmin);
            break;
          case 4:
            deleteResource(scanner, loginAdmin);
            break;
          case 5:
            queryResByKeyWord(scanner);
            break;
          case 6:
            queryAllReserveRecord(loginAdmin);
            break;
          case 7:
            acrossReserveRecord(scanner, loginAdmin);
            break;
          case 8:
            rejectReserveRecord(scanner, loginAdmin);
            break;
          case 9:
            queryPendingReserveRecord(loginAdmin);
            break;
          case 10:
            checkAllReserveState();
            break;
          case 11:
            checkTopResource(scanner);
            break;
          case 12:
            checkAllUserReserve();
            break;
          case 13:
            checkGlobalStatusStat();
            break;
          case 14:
            showAllOpLog();
            break;
          case 15:
            showUserOpLog(scanner);
            break;
          case 0:
            run = false;
            System.out.println("返回主菜单");
            break;
          default:
            System.out.println("暂未实现该选项");
        }
      } catch (BusinessException e) {
        System.out.println("【业务提示】" + e.getMessage());
      }
    }
  }

  /**
   * 控制台显示管理员菜单.
   */
  public void showAdminMenu() {
    System.out.println("\n--------管理员操作菜单--------");
    System.out.println("1 新增校园资源");
    System.out.println("2 查询全部资源");
    System.out.println("3 修改资源");
    System.out.println("4 删除资源");
    System.out.println("5 根据名称模糊查询资源");
    System.out.println("6 查询全部预约记录");
    System.out.println("7 预约审核【通过】");
    System.out.println("8 预约审核【驳回】");
    System.out.println("9 查询全部待审核预约");
    System.out.println("10 查看所有资源预约统计报表");
    System.out.println("11 查看热门资源Top排行");
    System.out.println("12 查看全部用户预约统计");
    System.out.println("13 查看全局预约状态汇总");
    System.out.println("14 查询全部操作日志");
    System.out.println("15 根据用户名筛选操作日志");
    System.out.println("0 返回上层主菜单");
    System.out.print("请输入选择：");
  }

  /**
   * 预约审核【驳回】.
   *
   * @param scanner    用于从控制台读取用户输入的Scanner对象.
   * @param loginAdmin 当前登录的管理员用户.
   */
  public void rejectReserveRecord(Scanner scanner, User loginAdmin) {
    scanner.nextLine();
    System.out.print("输入待审核预约记录ID：");
    final String recordId = scanner.nextLine();
    System.out.print("请输入驳回原因：");
    final String rejectReason = scanner.nextLine();
    Result<Void> rejectRes =
        reserveController.auditReject(loginAdmin.getRole(), recordId, rejectReason);
    System.out.println(rejectRes.getMsg());
  }

  /**
   * 预约审核【通过】.
   *
   * @param scanner    用于从控制台读取用户输入的Scanner对象.
   * @param loginAdmin 当前登录的管理员用户.
   */
  public void acrossReserveRecord(Scanner scanner, User loginAdmin) {
    scanner.nextLine();
    System.out.print("输入待审核预约记录ID：");
    final String recordId = scanner.nextLine();
    Result<Void> passRes = reserveController.auditPass(loginAdmin.getRole(), recordId);
    System.out.println(passRes.getMsg());
  }

  /**
   * 查询全部预约记录.
   *
   * @param loginAdmin 当前登录的管理员用户.
   */
  public void queryAllReserveRecord(User loginAdmin) {
    Result<List<ReserveRecord>> allReserve
        = reserveController.queryAllReserve(loginAdmin.getRole());
    if (allReserve.isSuccess()) {
      List<ReserveRecord> list = allReserve.getData();
      if (list.isEmpty()) {
        System.out.println("暂无预约记录");
      } else {
        list.forEach(System.out::println);
      }
    } else {
      System.out.println(allReserve.getMsg());
    }
  }

  /**
   * 根据名称模糊查询资源.
   *
   * @param scanner 用于从控制台读取用户输入的Scanner对象.
   */
  public void queryResByKeyWord(Scanner scanner) {
    scanner.nextLine();
    System.out.print("请输入查询关键词：");
    final String keyword = scanner.nextLine();
    Result<List<CampusResource>> queryRes = resourceController.queryByKeyword(keyword);
    if (queryRes.isSuccess()) {
      List<CampusResource> list = queryRes.getData();
      if (list.isEmpty()) {
        System.out.println("没有匹配的资源");
      } else {
        list.forEach(System.out::println);
      }
    }
  }

  /**
   * 删除资源.
   *
   * @param scanner    用于从控制台读取用户输入的Scanner对象.
   * @param loginAdmin 当前登录的管理员用户.
   */
  public void deleteResource(Scanner scanner, User loginAdmin) {
    scanner.nextLine();
    System.out.print("请输入要删除的资源ID：");
    final String delId = scanner.nextLine();
    Result<Void> delRes = resourceController.deleteResource(loginAdmin.getRole(), delId);
    System.out.println(delRes.getMsg());
  }

  /**
   * 修改资源.
   *
   * @param scanner    用于从控制台读取用户输入的Scanner对象.
   * @param loginAdmin 当前登录的管理员用户.
   */
  public void modifySource(Scanner scanner, User loginAdmin) {
    scanner.nextLine();
    System.out.print("请输入要修改的资源ID：");
    final String editId = scanner.nextLine();

    System.out.print("新资源名称(留空不修改)：");
    final String newName = scanner.nextLine();
    System.out.print("新资源类型(留空不修改)：");
    final String newType = scanner.nextLine();
    System.out.print("新位置(留空不修改)：");
    final String newLoc = scanner.nextLine();
    System.out.println("状态：1-可预约  2-占用  3-停用；直接回车不修改");
    System.out.print("请输入状态选项：");
    final String statusInput = scanner.nextLine();
    Integer statusOpt = null;
    if (!statusInput.isBlank()) {
      statusOpt = Integer.parseInt(statusInput);
    }
    System.out.print("新描述(留空不修改)：");
    final String newDesc = scanner.nextLine();

    Result<Void> updateResult = resourceController.updateResource(
        loginAdmin.getRole(), editId, newName, newType, newLoc, statusOpt, newDesc
    );
    System.out.println(updateResult.getMsg());
  }

  /**
   * 查询全部资源.
   *
   * @param loginAdmin 当前登录的管理员用户.
   */
  public void queryAllSource(User loginAdmin) {
    Result<List<CampusResource>> res
        = resourceController.queryAllResource(loginAdmin.getRole());
    if (res.isSuccess()) {
      List<CampusResource> list = res.getData();
      if (list.isEmpty()) {
        System.out.println("暂无资源数据");
      } else {
        list.forEach(System.out::println);
      }
    } else {
      System.out.println(res.getMsg());
    }
  }

  /**
   * 新增资源.
   *
   * @param scanner    用于从控制台读取用户输入的Scanner对象.
   * @param loginAdmin 当前登录的管理员用户.
   */
  public void addResource(Scanner scanner, User loginAdmin) {
    scanner.nextLine();
    System.out.print("请输入资源名称：");
    final String name = scanner.next();
    scanner.nextLine();
    System.out.print("请输入资源类型(教室/实验室/设备/场地)：");
    final String type = scanner.nextLine();
    System.out.print("请输入位置：");
    final String location = scanner.nextLine();
    System.out.print("请输入描述：");
    final String desc = scanner.nextLine();
    Result<Void> res = resourceController
        .addResource(loginAdmin.getRole(), name, type, location, desc);
    System.out.println(res.getMsg());
  }

  /**
   * 查询全部待审核预约记录.
   *
   * @param loginAdmin 当前登录的管理员用户.
   */
  private void queryPendingReserveRecord(User loginAdmin) {
    Result<List<ReserveRecord>> res = reserveController.queryPendingReserve(loginAdmin.getRole());
    if (res.isSuccess()) {
      List<ReserveRecord> list = res.getData();
      if (list.isEmpty()) {
        System.out.println("暂无待审核预约");
      } else {
        list.forEach(System.out::println);
      }
    } else {
      System.out.println(res.getMsg());
    }
  }

  private void checkAllReserveState() {
    Result<List<ResourceStatDTO>> result = reserveController.getResourceStat();
    if (!result.isSuccess()) {
      System.out.println("统计失败：" + result.getMsg());
      return;
    }
    System.out.println("\n---------- 资源预约统计报表 ----------");
    result.getData().forEach(System.out::println);
  }

  private void checkTopResource(Scanner scanner) {
    System.out.print("请输入排行条数：");
    int n;
    try {
      n = scanner.nextInt();
    // bug修复:nextInt() 抛的是 InputMismatchException，不是 NumberFormatException
    } catch (InputMismatchException e) {
      scanner.nextLine(); // 清掉非法输入，避免死循环
      System.out.println("数字格式错误");
      return;
    }
    Result<List<ResourceStatDTO>> result = reserveController.getHotResource(n);
    if (!result.isSuccess()) {
      System.out.println(result.getMsg());
      return;
    }
    System.out.println("\n-------- 热门资源 TOP" + n + " --------");
    result.getData().forEach(System.out::println);
  }

  private void checkAllUserReserve() {
    Result<Map<String, long[]>> result = reserveController.getUserStat();
    if (!result.isSuccess()) {
      System.out.println(result.getMsg());
      return;
    }
    System.out.println("\n---------- 用户预约统计 ----------");
    result.getData().forEach((username, arr) ->
        System.out.printf("用户：%-10s 总提交：%d 通过：%d 驳回：%d%n", username, arr[0], arr[1], arr[2]));
  }

  private void checkGlobalStatusStat() {
    Result<Map<ReserveStatus, Long>> result = reserveController.getGlobalStatusStat();
    if (!result.isSuccess()) {
      System.out.println(result.getMsg());
      return;
    }
    System.out.println("\n---------- 全局预约状态汇总 ----------");
    result.getData().forEach((status, count) -> System.out.println(status + "：" + count));
  }

  private void showAllOpLog() {
    Result<List<OperationLogRecord>> res = logController.queryAllLog();
    if (res.isSuccess()) {
      List<OperationLogRecord> data = res.getData();
      if (data.isEmpty()) {
        System.out.println("暂无操作日志");
      } else {
        data.forEach(System.out::println);
      }
    } else {
      System.out.println(res.getMsg());
    }
  }

  private void showUserOpLog(Scanner scanner) {
    scanner.nextLine();
    System.out.print("请输入要筛选的用户名：");
    String username = scanner.nextLine();
    Result<List<OperationLogRecord>> res = logController.queryLogByUsername(username);
    if (res.isSuccess()) {
      List<OperationLogRecord> data = res.getData();
      if (data.isEmpty()) {
        System.out.println("未找到该用户的操作日志");
      } else {
        data.forEach(System.out::println);
      }
    } else {
      System.out.println(res.getMsg());
    }
  }
}
