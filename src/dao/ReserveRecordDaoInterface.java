package dao;

import java.util.List;
import entity.ReserveRecord;

public interface ReserveRecordDaoInterface {
  List<ReserveRecord> findAll();
  void saveAll(List<ReserveRecord> reserveList);
}

