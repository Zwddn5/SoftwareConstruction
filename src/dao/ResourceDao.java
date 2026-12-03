package dao;

import entity.CampusResource;
import java.util.List;
import utils.FileUtil;

/**
 * 校园资源数据访问对象.
 */

public class ResourceDao implements ResourceDaoInterface {
  private final List<CampusResource> resourceList;


  /**
   * 构造方法.
   */

  private ResourceDao() {
    resourceList = FileUtil.loadResources();
  }

  /**
   * @return ResourceDao实例.
   */
  public static ResourceDao getInstance() {
    return new ResourceDao();
  }

  /**
   * 获取所有资源.
   *
   * @return 校园资源列表.
   */
  @Override
  public List<CampusResource> findAll() {
    return resourceList;
  }

  /**
   * 保存所有资源.
   *
   * @param list 校园资源列表.
   */
  @Override
  public void saveAll(List<CampusResource> list) {
    FileUtil.saveResources(list);
  }
}

