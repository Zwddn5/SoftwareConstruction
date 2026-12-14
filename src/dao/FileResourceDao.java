package dao;

import entity.CampusResource;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import utils.FileUtil;

/**
 * 校园资源数据访问对象.
 */

public class FileResourceDao implements ResourceDao {
  // 饿汉单例
  private static final FileResourceDao INSTANCE = new FileResourceDao();
  private final List<CampusResource> resourceList;

  private FileResourceDao() {
    resourceList = new CopyOnWriteArrayList<>(FileUtil.loadResources());
  }

  public static FileResourceDao getInstance() {
    return INSTANCE;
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
   * 保存全部资源.
   *
   * @param list 校园资源列表.
   */
  @Override
  public void saveAll(List<CampusResource> list) {
    FileUtil.saveResources(list);
  }
}

