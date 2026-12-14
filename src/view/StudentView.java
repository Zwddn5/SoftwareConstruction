package view;

import common.exception.BusinessException;
import common.result.Result;
import controller.ReserveController;
import controller.ResourceController;
import entity.CampusResource;
import entity.ReserveRecord;
import entity.User;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * 学生登录之后的界面.
 */

@SuppressWarnings("JavaPrintToLogpoint")
public class StudentView {
  private static final DateTimeFormatter FORMATTER
      = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private final ResourceController resourceController;
  private final ReserveController reserveController;

  /**
   * 构造方法.
   *
   * @param resourceController 资源控制器对象，用来操作资源.
   * @param reserveController  预约控制器对象，用来操作预约记录.
   */

  public StudentView(ResourceController resourceController, ReserveController reserveController) {
    this.resourceController = resourceController;
    this.reserveController = reserveController;
  }

  /**
   * 展示学生菜单.
   *
   * @param scanner      用于从控制台读取用户输入的Scanner对象.
   * @param loginStudent 登录的学生对象.
   */

  public void showMenu(Scanner scanner, User loginStudent) {
    boolean run = true;
    while (run) {
      showStuMenu();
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
            queryAvailableRes();
            break;
          case 2:
            resReserveRecordApplication(scanner, loginStudent);
            break;
          case 3:
            queryMyReserveRecord(loginStudent);
            break;
          case 4:
            cancelMyReserveRecord(scanner, loginStudent);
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
   * 控制台输出学生菜单.
   */
  public void showStuMenu() {
    System.out.println("\n--------学生操作菜单--------");
    System.out.println("1 查询可预约资源");
    System.out.println("2 提交资源预约申请");
    System.out.println("3 查询我的预约列表");
    System.out.println("4 取消我的预约");
    System.out.println("0 返回上层主菜单");
    System.out.print("请输入选择：");
  }

  /**
   * 取消我的预约记录.
   *
   * @param scanner      用于从控制台读取用户输入的Scanner对象.
   * @param loginStudent 登录的学生对象.
   */
  public void cancelMyReserveRecord(Scanner scanner, User loginStudent) {
    scanner.nextLine();
    System.out.print("请输入需要取消的预约记录ID：");
    final String recordId = scanner.nextLine();
    Result<Void> cancelRes = reserveController
        .cancelReserve(loginStudent.getUsername(), recordId);
    System.out.println(cancelRes.getMsg());
  }

  /**
   * 查询我的预约记录.
   *
   * @param loginStudent 登录的学生对象.
   */
  public void queryMyReserveRecord(User loginStudent) {
    Result<List<ReserveRecord>> myRes = reserveController
        .queryMyReserve(loginStudent.getUsername());
    if (myRes.isSuccess()) {
      List<ReserveRecord> list = myRes.getData();
      if (list.isEmpty()) {
        System.out.println("你暂无任何预约记录");
      } else {
        list.forEach(System.out::println);
      }
    }
  }

  /**
   * 提交资源预约申请.
   *
   * @param scanner      用于从控制台读取用户输入的Scanner对象.
   * @param loginStudent 登录的学生对象.
   */
  public void resReserveRecordApplication(Scanner scanner, User loginStudent) {
    scanner.nextLine();
    System.out.print("请输入要预约的资源ID：");
    final String resId = scanner.nextLine();

    System.out.println("请输入预约开始时间（格式 yyyy‑MM‑dd HH:mm:ss）");
    System.out.print("开始时间：");
    final String startStr = scanner.nextLine();

    System.out.println("请输入预约结束时间（格式 yyyy‑MM‑dd HH:mm:ss）");
    System.out.print("结束时间：");
    final String endStr = scanner.nextLine();

    System.out.print("预约备注：");
    final String remark = scanner.nextLine();

    // 解析时间字符串
    LocalDateTime start;
    LocalDateTime end;
    try {
      start = LocalDateTime.parse(startStr, FORMATTER);
      end = LocalDateTime.parse(endStr, FORMATTER);
    } catch (DateTimeParseException e) {
      System.out.println("【时间格式错误】请严格按照 yyyy‑MM‑dd HH:mm:ss 输入！");
      return;
    }

    Result<ReserveRecord> applyResult = reserveController.submitApply(
        loginStudent.getUsername(),
        resId,
        start.format(FORMATTER),
        end.format(FORMATTER),
        remark
    );
    System.out.println(applyResult.getMsg());
  }

  /**
   * 查询可预约资源.
   */
  public void queryAvailableRes() {
    Result<List<CampusResource>> res = resourceController.queryAvailableResources();
    if (res.isSuccess()) {
      List<CampusResource> list = res.getData();
      if (list.isEmpty()) {
        System.out.println("暂无可预约资源");
      } else {
        list.forEach(System.out::println);
      }
    }
  }
}
