import java.util.*;

/**
 * 图的抽象类，定义了图的基本操作
 */
public abstract class Graph {
    // 站点列表：用于将站点对象映射到距离矩阵的索引
    protected List<Busstop> stopsList;
    // 站点距离矩阵：存储任意两站之间的距离（用于快速查询）
    protected int[][] distanceMatrix;
    
    /**
     * 构造函数：创建图
     * @param stopsList 所有站点的列表
     * @param distanceMatrix 站点间的距离矩阵
     */
    public Graph(List<Busstop> stopsList, int[][] distanceMatrix) {
        this.stopsList = stopsList;
        this.distanceMatrix = distanceMatrix;
    }
    
    /**
     * 添加单向公交线路边
     * @param fromStop 起点站
     * @param toStop 终点站
     * @param routeIds 途经的线路编号
     */
    public abstract void addEdge(Busstop fromStop, Busstop toStop, String... routeIds);
    
    /**
     * 获取指定站点的所有邻接线路边
     * @param stop 要查询的站点
     * @return 该站点的所有邻接边列表
     */
    public abstract List<BusRouteEdge> getAdjacentEdges(Busstop stop);
    
    /**
     * 获取指定线路的所有站点（按顺序）
     * @param routeId 线路编号
     * @return 该线路的所有站点列表，如果线路不存在则返回空列表
     */
    public abstract List<Busstop> getRouteStops(String routeId);
    
    /**
     * 打印整个图的结构
     * 方便查看和调试
     */
    public abstract void printGraph();
    
    /**
     * 获取站点列表
     * @return 站点列表
     */
    public List<Busstop> getStopsList() {
        return stopsList;
    }
    
    /**
     * 获取距离矩阵
     * @return 距离矩阵
     */
    public int[][] getDistanceMatrix() {
        return distanceMatrix;
    }
}