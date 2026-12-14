package dao;

import entity.ReserveRecord;
import java.util.List;

public interface ReserveRecordDao {
  List<ReserveRecord> findAll();
  void saveAll(List<ReserveRecord> list);
}
