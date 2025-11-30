import java.util.*;

/**
 * 公交系统图类（邻接表实现）
 * 用于表示整个公交网络结构，包含所有站点和线路连接
 */
public class BusSystemGraph {
    // 邻接表：键是站点（顶点），值是该站点出发的所有线路边列表
    private Map<Busstop, List<BusRouteEdge>> adjacencyList;
    // 站点距离矩阵：存储任意两站之间的距离（用于快速查询）
    private int[][] distanceMatrix;
    // 站点列表：用于将站点对象映射到距离矩阵的索引
    private List<Busstop> stopsList;

    /**
     * 构造函数：创建公交系统图
     * @param stopsList 所有站点的列表
     * @param distanceMatrix 站点间的距离矩阵
     */
    public BusSystemGraph(List<Busstop> stopsList, int[][] distanceMatrix) {
        this.stopsList = stopsList;
        this.distanceMatrix = distanceMatrix;
        // 初始化邻接表为HashMap
        this.adjacencyList = new HashMap<>();
        
        // 为每个站点初始化一个空的边列表
        for (Busstop stop : stopsList) {
            adjacencyList.put(stop, new ArrayList<>());
        }
    }

    /**
     * 添加单向公交线路边
     * @param fromStop 起点站
     * @param toStop 终点站
     * @param routeIds 途经的线路编号
     */
    public void addEdge(Busstop fromStop, Busstop toStop, String... routeIds) {
        // 1. 获取起点站和终点站在矩阵中的索引
        int fromIndex = stopsList.indexOf(fromStop);
        int toIndex = stopsList.indexOf(toStop);
        
        // 检查站点是否存在于系统中
        if (fromIndex == -1 || toIndex == -1) {
            throw new IllegalArgumentException("站点不存在于系统中");
        }
        
        // 2. 从距离矩阵获取两站之间的距离
        int distance = distanceMatrix[fromIndex][toIndex];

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
     * 添加双向公交线路边（往返）
     * @param fromStop 起点站
     * @param toStop 终点站
     * @param routeIds 途经的线路编号
     */
    public void addBidirectionalEdge(Busstop fromStop, Busstop toStop, String... routeIds) {
        // 分别添加正向和反向的边
        addEdge(fromStop, toStop, routeIds);
        addEdge(toStop, fromStop, routeIds);
    }

    /**
     * 获取指定站点的所有邻接线路边
     * @param stop 要查询的站点
     * @return 该站点的所有邻接边列表
     */
    public List<BusRouteEdge> getAdjacentEdges(Busstop stop) {
        // 如果站点不存在，返回空列表
        return adjacencyList.getOrDefault(stop, new ArrayList<>());
    }

    /**
     * 打印整个公交系统图的结构
     * 方便查看和调试
     */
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
     * 主方法：测试公交系统图的功能
     */
    public static void main(String[] args) {
        // 1. 创建公交站点对象
        Busstop stop1 = new Busstop("火车站", 0);    // 编号0：火车站
        Busstop stop2 = new Busstop("市政府", 1);    // 编号1：市政府
        Busstop stop3 = new Busstop("人民广场", 2);  // 编号2：人民广场
        Busstop stop4 = new Busstop("体育馆", 3);    // 编号3：体育馆
        Busstop stop5 = new Busstop("汽车站", 4);    // 编号4：汽车站
        
        // 将站点放入列表（用于初始化图）
        List<Busstop> stopsList = Arrays.asList(stop1, stop2, stop3, stop4, stop5);

        // 2. 创建距离矩阵（随机生成1-10的距离）
        int stopCount = stopsList.size(); // 站点数量
        int[][] distanceMatrix = new int[stopCount][stopCount]; // 初始化矩阵
        Random random = new Random(); // 随机数生成器
        
        // 填充矩阵值
        for (int i = 0; i < stopCount; i++) {
            for (int j = 0; j < stopCount; j++) {
                if (i == j) {
                    // 站点到自身的距离为0
                    distanceMatrix[i][j] = 0;
                } else {
                    // 生成1-10的随机距离
                    distanceMatrix[i][j] = random.nextInt(10) + 1;
                }
            }
        }

        // 3. 创建公交系统图对象
        BusSystemGraph busGraph = new BusSystemGraph(stopsList, distanceMatrix);

        // 4. 添加公交线路边
        busGraph.addBidirectionalEdge(stop1, stop2, "1路", "5路"); // 1路、5路：火车站↔市政府
        busGraph.addBidirectionalEdge(stop2, stop3, "1路");        // 1路：市政府↔人民广场
        busGraph.addBidirectionalEdge(stop3, stop4, "1路", "3路"); // 1路、3路：人民广场↔体育馆
        busGraph.addBidirectionalEdge(stop2, stop5, "5路");        // 5路：市政府↔汽车站

        // 5. 打印整个公交系统图
        busGraph.printGraph();
    }
}
