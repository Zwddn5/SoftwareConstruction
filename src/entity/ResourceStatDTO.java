package entity;

/**
 * 资源状态统计实体.
 */
@SuppressWarnings("unused")
public class ResourceStatDTO {
  private String resourceId;
  private String resourceName;
  private long totalApplyCount;
  private long passCount;
  private long rejectCount;
  private long cancelCount;
  private double passRate;

  /**
   * 构造函数.
   *
   * @param resourceId 资源ID.
   * @param resourceName 资源名称.
   * @param totalApplyCount 总申请数.
   * @param passCount 通过数.
   * @param rejectCount 驳回数.
   * @param cancelCount 取消数.
   * @param passRate 通过率.
   */
  public ResourceStatDTO(String resourceId, String resourceName, long totalApplyCount,
                         long passCount, long rejectCount, long cancelCount, double passRate) {
    this.resourceId = resourceId;
    this.resourceName = resourceName;
    this.totalApplyCount = totalApplyCount;
    this.passCount = passCount;
    this.rejectCount = rejectCount;
    this.cancelCount = cancelCount;
    this.passRate = passRate;
  }

  // getter setter
  public String getResourceId() {
    return resourceId;
  }

  public void setResourceId(String resourceId) {
    this.resourceId = resourceId;
  }

  public String getResourceName() {
    return resourceName;
  }

  public void setResourceName(String resourceName) {
    this.resourceName = resourceName;
  }

  public long getTotalApplyCount() {
    return totalApplyCount;
  }

  public void setTotalApplyCount(long totalApplyCount) {
    this.totalApplyCount = totalApplyCount;
  }

  public long getPassCount() {
    return passCount;
  }

  public void setPassCount(long passCount) {
    this.passCount = passCount;
  }

  public long getRejectCount() {
    return rejectCount;
  }

  public void setRejectCount(long rejectCount) {
    this.rejectCount = rejectCount;
  }

  public long getCancelCount() {
    return cancelCount;
  }

  public void setCancelCount(long cancelCount) {
    this.cancelCount = cancelCount;
  }

  public double getPassRate() {
    return passRate;
  }

  public void setPassRate(double passRate) {
    this.passRate = passRate;
  }

  @Override
  public String toString() {
    return String.format(
        "资源ID:%-36s 名称:%-12s 总申请:%-3d 通过:%-3d 驳回:%-3d 取消:%-3d 通过率:%.2f%%",
        resourceId, resourceName, totalApplyCount,
        passCount, rejectCount, cancelCount, passRate * 100);
  }
}
