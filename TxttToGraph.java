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
}