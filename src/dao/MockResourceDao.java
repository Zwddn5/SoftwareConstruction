package dao;

import entity.CampusResource;
import java.util.ArrayList;
import java.util.List;

/**
 * 单元测试时资源的访问对象.
 */
public class MockResourceDao extends ResourceDao {
  // 内存集合：临时存放预约记录
  private List<CampusResource> data = new ArrayList<>();

  @Override
  public List<CampusResource> findAll() {
    return new ArrayList<>(data);
  }

  @Override
  public void saveAll(List<CampusResource> list) {
    this.data = new ArrayList<>(list);
  }
}
