package dao;

import entity.CampusResource;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import utils.FileUtil;

/**
 * 校园资源数据访问对象.
 */

public class ResourceDao {
  // 饿汉单例
  private static final ResourceDao INSTANCE = new ResourceDao();
  private final List<CampusResource> resourceList;

  private ResourceDao() {
    resourceList = new CopyOnWriteArrayList<>(FileUtil.loadResources());
  }

  public static ResourceDao getInstance() {
    return INSTANCE;
  }

  /**
   * 获取所有资源.
   *
   * @return 校园资源列表.
   */
  public List<CampusResource> findAll() {
    return resourceList;
  }

  /**
   * 保存全部资源.
   *
   * @param list 校园资源列表.
   */
  public void saveAll(List<CampusResource> list) {
    FileUtil.saveResources(list);
  }
}

