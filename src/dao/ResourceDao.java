package dao;

import entity.CampusResource;
import java.util.List;

public interface ResourceDao {
  List<CampusResource> findAll();
  void saveAll(List<CampusResource> list);
}
