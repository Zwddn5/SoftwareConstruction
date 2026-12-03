package dao;

import java.util.List;
import entity.CampusResource;

public interface ResourceDaoInterface {
  List<CampusResource> findAll();
  void saveAll(List<CampusResource> resourceList);
}

