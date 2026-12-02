package appstarter;

import java.util.Scanner;
import service.ReserveRecordService;
import service.ResourceService;
import service.UserService;
import uiconsole.AdminView;
import uiconsole.MainView;
import uiconsole.StudentView;

/**
 * 启动类.
 */

public class SystemMain {
  /**
   * 程序入口主类.
   */

  public static void main(String[] args) {
    UserService userService = new UserService();
    ResourceService resourceService = new ResourceService();
    ReserveRecordService reserveRecordService = new ReserveRecordService();
    Scanner scanner = new Scanner(System.in);
    AdminView adminView = new AdminView(resourceService, reserveRecordService);
    StudentView studentView = new StudentView(resourceService, reserveRecordService);
    MainView mainView = new MainView(userService, adminView, studentView, scanner);
    mainView.start();
    scanner.close();
  }
}
