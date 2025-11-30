import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 公交线路边类（图的边）
 * 用于表示两个站点之间的线路连接，包含距离和途经线路编号
 */
public class BusRouteEdge {
    // 起点站
    private Busstop fromStop;    
    // 终点站
    private Busstop toStop;      
    // 两站之间的距离（权重）
    private int distance;        
    // 途经的线路编号集合（支持多条线路共享同一段路）
    private Set<String> routeIds; 

    /**
     * 构造函数：创建线路边对象
     * @param fromStop 起点站
     * @param toStop 终点站
     * @param distance 两站距离
     * @param routeIds 途经的线路编号（可变参数）
     */
    public BusRouteEdge(Busstop fromStop, Busstop toStop, int distance, String... routeIds) {
        this.fromStop = fromStop;
        this.toStop = toStop;
        this.distance = distance;
        // 将可变参数转换为HashSet存储，避免重复线路
        this.routeIds = new HashSet<>(Arrays.asList(routeIds));
    }

    // Getter方法：获取起点站
    public Busstop getFromStop() { return fromStop; }
    // Getter方法：获取终点站
    public Busstop getToStop() { return toStop; }
    // Getter方法：获取两站距离
    public int getDistance() { return distance; }
    // Getter方法：获取途经线路编号集合
    public Set<String> getRouteIds() { return routeIds; }

    /**
     * 为当前线路边添加新的线路编号
     * @param routeId 要添加的线路编号
     */
    public void addRouteId(String routeId) {
        routeIds.add(routeId);
    }

    /**
     * 重写toString方法：自定义边的字符串表示形式
     * 方便打印输出线路信息
     */
    @Override
    public String toString() {
        return fromStop + " -> " + toStop + 
               " [距离: " + distance + ", 线路: " + String.join(",", routeIds) + "]";
    }
}
