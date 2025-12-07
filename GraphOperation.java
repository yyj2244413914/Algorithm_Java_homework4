import java.util.List;

public class GraphOperation {
    public void printRoute(BusSystemGraph graph, int route) {
        // 将route转换为字符串
        String routeId = String.valueOf(route);
        
        // 获取该线路的所有站点
        List<Busstop> routeStops = graph.getRouteStops(routeId);
        
        // 检查是否找到了该线路
        if (routeStops.isEmpty()) {
            System.out.println("未找到线路：" + route);
            return;
        }
        
        // 打印线路信息
        System.out.println("\n线路 " + route + " 的所有站点：");
        System.out.println("站点数：" + routeStops.size());
        System.out.println("========================================");
        
        // 打印每个站点
        for (int i = 0; i < routeStops.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, routeStops.get(i).getName());
        }
        
        System.out.println("========================================");
    }

    public void printStops(BusSystemGraph graph, Busstop stop) {
        // 获取该站点的所有邻接线路边
        List<BusRouteEdge> edges = graph.getAdjacentEdges(stop);
        
        // 检查是否找到了该站点
        if (edges.isEmpty()) {
            System.out.println("未找到站点：" + stop);
            return;
        }
        
        // 打印站点信息
        System.out.println("\n站点 " + stop + " 的所有邻接线路：");
        System.out.println("线路数：" + edges.size());
        System.out.println("========================================");
        
        // 打印每个邻接线路
        for (BusRouteEdge edge : edges) {
            System.out.println(edge);
        }
        
        System.out.println("========================================");
    }

    public void getMinDistance(BusSystemGraph graph, Busstop fromStop, Busstop toStop) {
        // 调用Dijkstra算法计算最短路径
        Dijkstra dijkstra = new Dijkstra(graph);
        dijkstra.execute(fromStop);
        
        // 获取最短距离
        double minDistance = dijkstra.getDistance(toStop);
        
        // 打印结果
        System.out.println("\n从 " + fromStop + " 到 " + toStop + " 的最短距离为：" + minDistance);
    }
    
    public void printOptimalRoute(BusSystemGraph graph, Busstop fromStop, Busstop toStop) {
        // 调用Dijkstra算法计算最优乘车方案
        Dijkstra dijkstra = new Dijkstra(graph);
        dijkstra.execute(fromStop);
        
        // 获取最短距离
        double minDistance = dijkstra.getDistance(toStop);
        
        // 如果无法到达
        if (minDistance == Double.POSITIVE_INFINITY) {
            System.out.println("\n无法从 " + fromStop + " 到达 " + toStop);
            return;
        }
        
        // 获取最优乘车方案
        List<Dijkstra.RouteSegment> routeSegments = dijkstra.getOptimalRoute(toStop);
        
        // 打印结果
        System.out.println("\n=== 最优乘车方案 ===");
        System.out.println("起点：" + fromStop);
        System.out.println("终点：" + toStop);
        System.out.println("总距离：" + minDistance);
        System.out.println("乘车方案：");
        
        for (int i = 0; i < routeSegments.size(); i++) {
            Dijkstra.RouteSegment segment = routeSegments.get(i);
            System.out.printf("%d. %s\n", i + 1, segment);
        }
        
        System.out.println("=== 乘车方案结束 ===");
    }
}
