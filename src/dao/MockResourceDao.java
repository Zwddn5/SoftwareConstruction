package dao;

import entity.CampusResource;

import java.util.ArrayList;
import java.util.List;

public class MockResourceDao extends ResourceDao {
  // 内存集合：临时存放预约记录
  private List<CampusResource> data = new ArrayList<>();

  @Override
  public List<CampusResource> findAll() {
    return data;
  }

  @Override
  public void saveAll(List<CampusResource> list) {
    this.data = new ArrayList<>(list);
  }
}
