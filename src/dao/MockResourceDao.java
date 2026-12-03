package dao;

import entity.CampusResource;
import java.util.ArrayList;
import java.util.List;

/**
 * 单元测试时资源的访问对象.
 */
public class MockResourceDao implements ResourceDaoInterface {
  // 内存集合：临时存放预约记录
  private List<CampusResource> data = new ArrayList<>();
  public MockResourceDao() {
  }
  public List<CampusResource> findAll() {
    return new ArrayList<>(data);
  }
  public void saveAll(List<CampusResource> list) {
    this.data = new ArrayList<>(list);
  }
}
