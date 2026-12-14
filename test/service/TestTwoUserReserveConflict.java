package service;

import dao.FileReserveRecordDao;
import dao.FileResourceDao;
import dao.FileUserDao;
import entity.CampusResource;
import entity.ReserveRecord;
import enums.ReserveStatus;
import entity.User;
import common.result.Result;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@SuppressWarnings("JavaPrintToLogpoint")
public class TestTwoUserReserveConflict {
  public static void main(String[] args) {
    FileReserveRecordDao reserveRecordDao = FileReserveRecordDao.getInstance();
    FileResourceDao resourceDao = FileResourceDao.getInstance();
    FileUserDao userDao = FileUserDao.getInstance();
    ReserveRecordService reserveRecordService = ReserveRecordService.getInstance();

    List<User> allUsers = userDao.findAll();
    Optional<User> optStu1 = allUsers.stream()
        .filter(u -> "Zw".equals(u.getUsername()))
        .findFirst();
    Optional<User> optStu2 = allUsers.stream()
        .filter(u -> "Dn".equals(u.getUsername()))
        .findFirst();

    if(optStu1.isEmpty() || optStu2.isEmpty()){
      System.out.println("错误：user.txt缺少Zw/Dn账号");
      return;
    }
    User stu01 = optStu1.get();
    User stu02 = optStu2.get();
    System.out.println("测试用户1："+stu01.getUsername());
    System.out.println("测试用户2："+stu02.getUsername());

    List<CampusResource> allRes = resourceDao.findAll();
    System.out.println("\n====当前系统全部资源列表====");
    for(CampusResource r : allRes){
      System.out.println("资源ID:"+r.getId()+" | 名称:"+r.getName()+" | 状态:"+r.getStatus());
    }

    String targetResId = "R9C8CD1"; // 换成你自己可用资源ID

    LocalDateTime stu1Start = LocalDateTime.of(2026,12,26,9,0);
    LocalDateTime stu1End = LocalDateTime.of(2026,12,26,11,0);
    LocalDateTime stu2Start = LocalDateTime.of(2026,12,26,10,0);
    LocalDateTime stu2End = LocalDateTime.of(2026,12,26,12,0);

    Result<ReserveRecord> res1 = reserveRecordService.submitApply(
        stu01.getUsername(),
        targetResId,
        stu1Start,
        stu1End,
        "第一个学生预约测试"
    );
    System.out.println("\n=====stu01提交预约结果=====");
    System.out.println("成功？"+res1.isSuccess());
    System.out.println("返回消息："+res1.getMsg());

    if(!res1.isSuccess()){
      System.out.println("stu01预约失败，测试直接终止");
      return;
    }

    ReserveRecord recordStu1 = res1.getData();
    System.out.println("stu01生成预约记录ID："+recordStu1.getRecordId()+"，状态："+recordStu1.getRecordId()+"，状态："+recordStu1.getStatus());

    // 修改内存状态 + 写入文件
    List<ReserveRecord> reserveList = reserveRecordDao.findAll();
    for(ReserveRecord r : reserveList){
      if(r.getRecordId().equals(recordStu1.getRecordId())){
        r.setStatus(ReserveStatus.PASS);
        break;
      }
    }
    reserveRecordDao.saveAll(reserveList);
    System.out.println("\n>>>已模拟管理员审核通过stu01预约，状态变为PASS并写入文件");

    // =========【重点修复】重新new DAO和Service！强制从txt重读数据！=========
    System.out.println(">>> 重新加载DAO，读取最新文件数据");
    reserveRecordDao = FileReserveRecordDao.getInstance();
    reserveRecordService = ReserveRecordService.getInstance();

    Result<ReserveRecord> res2 = reserveRecordService.submitApply(
        stu02.getUsername(),
        targetResId,
        stu2Start,
        stu2End,
        "第二个学生冲突预约测试"
    );
    System.out.println("\n=====stu02提交冲突时段预约结果（预期失败）=====");
    System.out.println("成功？"+res2.isSuccess());
    System.out.println("返回消息："+res2.getMsg());

    System.out.println("\n测试结束");
  }
}
