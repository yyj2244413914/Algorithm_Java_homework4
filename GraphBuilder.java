import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * 负责第二遍扫描文件，构建线路边和站点列表
 */
public class GraphBuilder {
    // 公交系统图
    private BusSystemGraph graph;
    // 用于存储线路到站点列表的映射，键是线路编号，值是该线路的站点列表
    private Map<String, List<Busstop>> routeStopsMap;
    // 站点映射
    private Map<String, Busstop> stopMap;
    
    /**
     * 构造函数
     * @param stopMap 站点映射
     * @param stopsList 站点列表
     * @param distanceMatrix 距离矩阵
     */
    public GraphBuilder(Map<String, Busstop> stopMap, List<Busstop> stopsList, int[][] distanceMatrix) {
        this.stopMap = stopMap;
        this.routeStopsMap = new HashMap<>();
        // 创建公交系统图
        this.graph = new BusSystemGraph(stopsList, distanceMatrix);
    }
    
    /**
     * 第二遍扫描文件，构建线路边和站点列表
     * @param filePath 公交线路文本文件路径
     * @return 构建完成的公交系统图
     */
    public BusSystemGraph buildGraph(String filePath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            String currentRoute = null;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // 检查是否是线路编号行（纯数字）
                if (line.matches("\\d+")) {
                    currentRoute = line;
                } else if (currentRoute != null && line.contains("：")) {
                    // 处理站点行，构建线路边
                    String stopsPart = line.split("：")[1];
                    String[] stops = stopsPart.split("、");
                    
                    // 创建线路的站点列表
                    List<Busstop> routeStops = new ArrayList<>();
                    
                    // 添加相邻站点之间的边，并收集线路站点
                    for (int i = 0; i < stops.length; i++) {
                        Busstop stop = stopMap.get(stops[i]);
                        routeStops.add(stop);
                        
                        if (i < stops.length - 1) {
                            Busstop fromStop = stop;
                            Busstop toStop = stopMap.get(stops[i + 1]);
                            
                            // 添加边到图中，使用线路编号作为边的标记
                            graph.addEdge(fromStop, toStop, currentRoute);
                        }
                    }
                    
                    // 将线路的站点列表添加到映射中（如果是首次添加该线路）
                    if (!routeStopsMap.containsKey(currentRoute)) {
                        routeStopsMap.put(currentRoute, routeStops);
                    }
                }
            }
            
            // 将按顺序的线路站点映射设置到公交系统图中
            graph.setRouteStopsMap(routeStopsMap);
            
            System.out.println("成功构建公交系统图！");
            System.out.println("总站点数：" + stopMap.size());
            System.out.println("总线路数：" + routeStopsMap.size());
            
            return graph;
            
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 获取公交系统图
     * @return 公交系统图
     */
    public BusSystemGraph getGraph() {
        return graph;
    }
    
    /**
     * 打印指定线路的完整站点列表
     * @param routeId 线路编号
     */
    public void printRouteStops(String routeId) {
        if (!routeStopsMap.containsKey(routeId)) {
            System.out.println("未找到线路：" + routeId);
            return;
        }
        
        List<Busstop> stops = routeStopsMap.get(routeId);
        System.out.println("\n线路 " + routeId + " 的完整站点列表：");
        System.out.println("站点数：" + stops.size());
        System.out.println("========================================");
        
        for (int i = 0; i < stops.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, stops.get(i).getName());
        }
        
        System.out.println("========================================");
    }
    
    /**
     * 打印多条线路的完整站点列表
     * @param routeIds 线路编号数组
     */
    public void printMultipleRouteStops(String... routeIds) {
        for (String routeId : routeIds) {
            printRouteStops(routeId);
        }
    }
    
    /**
     * 获取线路到站点列表的映射
     * @return 线路站点映射
     */
    public Map<String, List<Busstop>> getRouteStopsMap() {
        return routeStopsMap;
    }
}