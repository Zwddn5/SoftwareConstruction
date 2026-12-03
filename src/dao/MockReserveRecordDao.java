package dao;

import entity.ReserveRecord;
import java.util.ArrayList;
import java.util.List;

/**
 * 做单元测试时用的假dao包，防止测试数据写入文件，导致文件内容不断增多.
 */
public class MockReserveRecordDao implements ReserveRecordDaoInterface {
  // 内存集合：临时存放预约记录
  private List<ReserveRecord> memoryList = new ArrayList<>();

  @Override
  public List<ReserveRecord> findAll() {
    return new ArrayList<>(memoryList);
  }

  @Override
  public void saveAll(List<ReserveRecord> list) {
    memoryList = new ArrayList<>(list);
  }
}
