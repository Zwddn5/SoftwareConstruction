package app;

import controller.LogController;
import controller.ReserveController;
import controller.ResourceController;
import controller.UserController;
import java.util.Scanner;
import view.AdminView;
import view.MainView;
import view.StudentView;

/**
 * 启动类.
 */

public class SystemMain {
  /**
   * 程序入口主类.
   */

  public static void main(String[] args) {
    UserController userController = new UserController();
    ResourceController resourceController = new ResourceController();
    ReserveController reserveController = new ReserveController();
    LogController logController = new LogController();
    Scanner scanner = new Scanner(System.in);
    AdminView adminView = new AdminView(resourceController, reserveController, logController);
    StudentView studentView = new StudentView(resourceController, reserveController);
    MainView mainView = new MainView(userController, adminView, studentView, scanner);
    mainView.start();
    scanner.close();
  }
}
