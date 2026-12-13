package controller;

import common.aspect.LogAspect;
import common.exception.BusinessException;
import common.result.Result;
import entity.CampusResource;
import java.util.List;
import service.ResourceService;

/**
 * 资源控制器，作为视图层与资源服务层之间的桥梁.
 * 负责资源增删改查请求的参数校验与结果包装.
 * 具体业务规则由 ResourceService 完成.
 */
@SuppressWarnings("unchecked")
public class ResourceController {

  private final ResourceService resourceService;
  private final LogAspect logAspect;

  /**
   * 构造方法，通过单例方法获取资源服务实例.
   */
  public ResourceController() {
    this.resourceService = ResourceService.getInstance();
    this.logAspect = LogAspect.getInstance();
  }

  /**
   * 新增校园资源.
   *
   * @param role     当前登录用户角色
   * @param name     资源名称
   * @param type     资源类型
   * @param location 资源位置
   * @param desc     资源描述
   * @return 新增结果
   */
  public Result<Void> addResource(String role, String name, String type,
                                  String location, String desc) {
    if (name == null || name.isBlank()) {
      return Result.fail("资源名称不能为空");
    }
    try {
      Object obj = logAspect.invoke(
          resourceService,
          "addResource",
          new Class<?>[] {String.class, String.class, String.class, String.class, String.class},
          new Object[] {role, name, type, location, desc}, "admin");
      return (Result<Void>) obj;
    } catch (Exception e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 查询全部资源.
   *
   * @param role 当前登录用户角色
   * @return 资源列表结果
   */
  public Result<List<CampusResource>> queryAllResource(String role) {
    try {
      return resourceService.queryAllResource(role);
    } catch (BusinessException e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 查询当前可预约的资源.
   *
   * @return 可预约资源列表结果
   */
  public Result<List<CampusResource>> queryAvailableResources() {
    try {
      return resourceService.queryAvailableResources();
    } catch (BusinessException e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 根据关键词模糊查询资源.
   *
   * @param keyword 查询关键词
   * @return 匹配到的资源列表结果
   */
  public Result<List<CampusResource>> queryByKeyword(String keyword) {
    if (keyword == null || keyword.isBlank()) {
      return Result.fail("查询关键词不能为空");
    }
    try {
      return resourceService.queryResourceByKeyword(keyword);
    } catch (BusinessException e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 修改资源信息，字段留空表示不修改.
   *
   * @param role     当前登录用户角色
   * @param editId   待修改的资源ID
   * @param newName  新资源名称
   * @param newType  新资源类型
   * @param newLoc   新资源位置
   * @param statusOpt 状态选项，1-可预约 2-占用 3-停用，null 表示不修改
   * @param newDesc  新资源描述
   * @return 修改结果
   */
  public Result<Void> updateResource(String role, String editId, String newName,
                                     String newType, String newLoc,
                                     Integer statusOpt, String newDesc) {
    if (editId == null || editId.isBlank()) {
      return Result.fail("资源ID不能为空");
    }
    try {
      Object obj = logAspect.invoke(
          resourceService,
          "updateResource",
          new Class<?>[] {String.class, String.class, String.class, String.class, String.class,
              Integer.class, String.class},
          new Object[] {role, editId, newName, newType, newLoc, statusOpt, newDesc}, "admin");
      return (Result<Void>) obj;
    } catch (Exception e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 删除指定资源.
   *
   * @param role  当前登录用户角色
   * @param delId 待删除的资源ID
   * @return 删除结果
   */
  public Result<Void> deleteResource(String role, String delId) {
    if (delId == null || delId.isBlank()) {
      return Result.fail("资源ID不能为空");
    }
    try {
      Object obj = logAspect.invoke(
          resourceService,
          "deleteResource",
          new Class<?>[] {String.class, String.class},
          new Object[] {role, delId}, "admin");
      return (Result<Void>) obj;
    } catch (Exception e) {
      return Result.fail(e.getMessage());
    }
  }
}
