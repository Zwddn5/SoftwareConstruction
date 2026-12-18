package view;

import common.exception.BusinessException;
import common.result.Result;
import controller.UserController;
import entity.User;
import java.util.Scanner;

/**
 * 主菜单，实现登录和注册功能，根据登录角色的不同展示不同的界面.
 */

public class MainView {

  private final UserController userController;
  private final AdminView adminView;
  private final StudentView studentView;
  private final Scanner scanner;

  /**
   * 构造方法.
   *
   * @param userController 用户控制器对象，实现登录注册功能.
   * @param adminView 管理员视图对象，实现管理员功能.
   * @param studentView 学生视图对象，实现学生功能.
   * @param scanner 输入对象，实现用户输入.
   */

  public MainView(UserController userController, AdminView adminView,
                  StudentView studentView, Scanner scanner) {
    this.userController = userController;
    this.adminView = adminView;
    this.studentView = studentView;
    this.scanner = scanner;
  }

  /**
   * 启动主菜单循环.
   */

  public void start() {
    boolean running = true;
    while (running) {
      printMainView();
      int choice;
      try {
        choice = scanner.nextInt();
      } catch (Exception e) {
        scanner.nextLine();
        System.out.println("请输入合法数字！");
        continue;
      }
      switch (choice) {
        case 1:
          try {
            login();
          } catch (BusinessException e) {
            System.out.println("【业务提示】" + e.getMessage());
          }
          break;

        case 2:
          try {
            resister();
          } catch (BusinessException e) {
            System.out.println("【业务提示】" + e.getMessage());
          }
          break;

        case 0:
          System.out.println("退出");
          running = false;
          break;

        default:
          System.out.println("无效选项，请重新选择");
      }
    }
  }

  /**
   * 控制台输出主菜单.
   */
  public void printMainView() {
    System.out.println("\n====校园资源预约系统====");
    System.out.println("1. 用户登录");
    System.out.println("2. 用户注册");
    System.out.println("0. 退出系统");
    System.out.print("请输入你的选择：");
  }

  /**
   * 用户注册功能.
   */
  public void resister() {
    scanner.nextLine();
    System.out.println("==== 用户注册 ====");
    System.out.print("请输入用户名：");
    String username = scanner.next();
    System.out.print("请输入密码：");
    String password = scanner.next();

    Result<Void> regResult = userController.register(username, password);
    System.out.println(regResult.getMsg());
  }

  /**
   * 用户登录功能.
   */
  public void login() {
    scanner.nextLine();
    System.out.println("==== 用户登录 ====");
    System.out.print("请输入用户名：");
    String username = scanner.next();
    System.out.print("请输入密码：");
    String password = scanner.next();

    Result<User> loginResult = userController.login(username, password);
    // bug修复，如果不判断，如果密码错误调用result.fail()方法时，date字段是null
    // 后面进入菜单时会调用user.getRole()方法，会报空指针异常
    if (!loginResult.isSuccess()) {
      System.out.println(loginResult.getMsg());
      return;
    }
    User loginUser = loginResult.getData();
    System.out.println(loginResult.getMsg());

    // 根据角色进入不同子菜单
    if ("admin".equals(loginUser.getRole())) {
      adminView.showMenu(scanner, loginUser);
    } else {
      studentView.showMenu(scanner, loginUser);
    }
  }
}

