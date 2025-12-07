import java.util.*;

/**
 * 公交系统图类（邻接表实现）
 * 用于表示整个公交网络结构，包含所有站点和线路连接
 */
public class BusSystemGraph extends Graph {
    // 邻接表：键是站点（顶点），值是该站点出发的所有线路边列表
    private Map<Busstop, List<BusRouteEdge>> adjacencyList;
    // 线路站点映射：键是线路编号，值是该线路的站点列表（按顺序）
    private Map<String, List<Busstop>> routeStopsMap;

    /**
     * 构造函数：创建公交系统图
     * @param stopsList 所有站点的列表
     * @param distanceMatrix 站点间的距离矩阵
     */
    public BusSystemGraph(List<Busstop> stopsList, int[][] distanceMatrix) {
        super(stopsList, distanceMatrix);
        // 初始化邻接表为HashMap
        this.adjacencyList = new HashMap<>();
        // 初始化线路站点映射为HashMap
        this.routeStopsMap = new HashMap<>();
        
        // 为每个站点初始化一个空的边列表
        for (Busstop stop : stopsList) {
            adjacencyList.put(stop, new ArrayList<>());
        }
    }
    
    /**
     * 设置线路站点映射
     * @param routeStopsMap 线路站点映射
     */
    public void setRouteStopsMap(Map<String, List<Busstop>> routeStopsMap) {
        this.routeStopsMap = routeStopsMap;
    }
    
    /**
     * 获取线路站点映射
     * @return 线路站点映射
     */
    public Map<String, List<Busstop>> getRouteStopsMap() {
        return routeStopsMap;
    }

    /**
     * 添加单向公交线路边
     * @param fromStop 起点站
     * @param toStop 终点站
     * @param routeIds 途经的线路编号
     */
    @Override
    public void addEdge(Busstop fromStop, Busstop toStop, String... routeIds) {
        // 1. 获取起点站和终点站在矩阵中的索引
        int fromIndex = super.getStopsList().indexOf(fromStop);
        int toIndex = super.getStopsList().indexOf(toStop);
        
        // 检查站点是否存在于系统中
        if (fromIndex == -1 || toIndex == -1) {
            throw new IllegalArgumentException("站点不存在于系统中");
        }
        
        // 2. 从距离矩阵获取两站之间的距离
        int distance = super.getDistanceMatrix()[fromIndex][toIndex];

        // 3. 检查该边是否已存在（避免重复创建）
        List<BusRouteEdge> edges = adjacencyList.get(fromStop);
        for (BusRouteEdge edge : edges) {
            // 如果已存在相同的终点，直接添加线路编号
            if (edge.getToStop().equals(toStop)) {
                for (String routeId : routeIds) {
                    edge.addRouteId(routeId);
                }
                return; // 添加完成后返回，不再执行后续代码
            }
        }

        // 4. 如果边不存在，创建新的线路边并添加到邻接表
        BusRouteEdge newEdge = new BusRouteEdge(fromStop, toStop, distance, routeIds);
        edges.add(newEdge);
    }



    /**
     * 获取指定站点的所有邻接线路边
     * @param stop 要查询的站点
     * @return 该站点的所有邻接边列表
     */
    @Override
    public List<BusRouteEdge> getAdjacentEdges(Busstop stop) {
        // 如果站点不存在，返回空列表
        return adjacencyList.getOrDefault(stop, new ArrayList<>());
    }

    /**
     * 打印整个公交系统图的结构
     * 方便查看和调试
     */
    @Override
    public void printGraph() {
        System.out.println("=== 公交系统图 ===");
        // 遍历邻接表中的每个站点及其边列表
        for (Map.Entry<Busstop, List<BusRouteEdge>> entry : adjacencyList.entrySet()) {
            Busstop stop = entry.getKey();
            List<BusRouteEdge> edges = entry.getValue();
            
            System.out.println(stop + " 的邻接线路：");
            // 如果没有邻接线路
            if (edges.isEmpty()) {
                System.out.println("  无");
                continue;
            }
            // 打印每条邻接线路的信息
            for (BusRouteEdge edge : edges) {
                System.out.println("  " + edge);
            }
        }
    }
    
    /**
     * 获取指定线路的所有站点（按顺序）
     * @param routeId 线路编号
     * @return 该线路的所有站点列表，如果线路不存在则返回空列表
     */
    @Override
    public List<Busstop> getRouteStops(String routeId) {
        // 首先从按顺序的线路站点映射中获取
        if (routeStopsMap.containsKey(routeId)) {
            return routeStopsMap.get(routeId);
        }
        
        // 如果没有找到，使用原来的方法（随机顺序）
        Set<Busstop> routeStopsSet = new HashSet<>();
        
        // 遍历所有边，收集属于指定线路的站点
        for (Map.Entry<Busstop, List<BusRouteEdge>> entry : adjacencyList.entrySet()) {
            List<BusRouteEdge> edges = entry.getValue();
            
            for (BusRouteEdge edge : edges) {
                if (edge.getRouteIds().contains(routeId)) {
                    // 如果边属于指定线路，添加起点和终点到集合中
                    routeStopsSet.add(edge.getFromStop());
                    routeStopsSet.add(edge.getToStop());
                }
            }
        }
        
        // 转换为列表返回
        return new ArrayList<>(routeStopsSet);
    }
    
    /**
     * 获取邻接表
     * @return 邻接表
     */
    public Map<Busstop, List<BusRouteEdge>> getAdjacencyList() {
        return adjacencyList;
    }
}
