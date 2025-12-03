import java.util.*;

/**
 * 主程序类，用于整合StopCollector和GraphBuilder的功能
 */
public class TxttToGraph {
    // 公交系统图
    private BusSystemGraph graph;
    // 用于存储线路到站点列表的映射，键是线路编号，值是该线路的站点列表
    private Map<String, List<Busstop>> routeStopsMap;
    // 站点映射
    private Map<String, Busstop> stopMap;
    
    /**
     * 构造函数
     */
    public TxttToGraph() {
        this.routeStopsMap = new HashMap<>();
    }
    
    /**
     * 从文本文件加载公交线路数据并构建图
     * @param filePath 公交线路文本文件路径
     * @return 构建完成的公交系统图
     */
    public BusSystemGraph loadFromFile(String filePath) {
        // 第一步：使用StopCollector收集站点和距离矩阵
        StopCollector stopCollector = new StopCollector();
        
        // 直接收集站点并生成距离矩阵
        stopCollector.collectStops(filePath);
        
        // 保存生成的距离矩阵到文件
        String distanceMatrixFile = "distance_matrix.txt";
        stopCollector.saveDistanceMatrix(distanceMatrixFile);
        
        // 第二步：使用GraphBuilder构建线路边和站点列表
        GraphBuilder graphBuilder = new GraphBuilder(
            stopCollector.getStopMap(),
            stopCollector.getStopsList(),
            stopCollector.getDistanceMatrix()
        );
        
        this.graph = graphBuilder.buildGraph(filePath);
        this.stopMap = stopCollector.getStopMap();
        
        return this.graph;
    }
    
    /**
     * 获取指定名称的站点对象
     * @param stopName 站点名称
     * @return 站点对象，如果不存在返回null
     */
    public Busstop getStop(String stopName) {
        return stopMap != null ? stopMap.get(stopName) : null;
    }
    
    /**
     * 主方法，用于测试使用StopCollector和GraphBuilder的新功能
     */
    public static void main(String[] args) {
        String filePath = "xi_an_bus_lines.txt";
        
        // 使用新的分离类实现
        System.out.println("===== 使用新的分离类实现 =====");
        
        // 创建TxttToGraph实例，该实例会自动管理距离矩阵的加载和保存
        TxttToGraph txttToGraph = new TxttToGraph();
        BusSystemGraph graph = txttToGraph.loadFromFile(filePath);
        
        if (graph != null) {
            // 打印图的一部分信息进行测试
            System.out.println("\n打印部分站点的邻接线路：");
            
            // 获取一些站点并打印其邻接线路
            Busstop stop1 = txttToGraph.getStop("城南客运站");
            Busstop stop2 = txttToGraph.getStop("小寨");
            
            if (stop1 != null) {
                System.out.println("\n" + stop1 + " 的邻接线路：");
                List<BusRouteEdge> edges1 = graph.getAdjacentEdges(stop1);
                for (BusRouteEdge edge : edges1) {
                    System.out.println("  " + edge);
                }
            }
            
            if (stop2 != null) {
                System.out.println("\n" + stop2 + " 的邻接线路：");
                List<BusRouteEdge> edges2 = graph.getAdjacentEdges(stop2);
                for (BusRouteEdge edge : edges2) {
                    System.out.println("  " + edge);
                }
            }
            
            // 直接使用当前实例的graphBuilder来访问其方法
            // 打印几条线路的完整站点列表
            System.out.println("\n打印指定线路的完整站点列表：");
            // 注意：由于graphBuilder是局部变量，我们需要重新创建它来访问printMultipleRouteStops方法
            StopCollector stopCollector = new StopCollector();
            stopCollector.collectStops(filePath);
            GraphBuilder graphBuilder = new GraphBuilder(
                stopCollector.getStopMap(),
                stopCollector.getStopsList(),
                stopCollector.getDistanceMatrix()
            );
            // 必须先调用buildGraph方法构建线路站点映射
            graphBuilder.buildGraph(filePath);
            graphBuilder.printMultipleRouteStops("106", "14", "18");
        }
        
        // 测试距离矩阵的固定性
        System.out.println("\n===== 测试距离矩阵的固定性 =====");
        StopCollector testCollector = new StopCollector();
        testCollector.collectStops(filePath);
        int[][] distanceMatrix = testCollector.getDistanceMatrix();
        if (distanceMatrix.length > 0) {
            System.out.println("距离矩阵[0][1]：" + distanceMatrix[0][1] + "米");
            System.out.println("距离矩阵[1][2]：" + distanceMatrix[1][2] + "米");
            System.out.println("距离矩阵[2][3]：" + distanceMatrix[2][3] + "米");
            System.out.println("每次运行程序，这些距离值应该保持不变！");
        }
    }
}