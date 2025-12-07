import java.util.*;

/**
 * Dijkstra算法实现类
 * 用于计算公交系统图中的最短路径和最优乘车方案
 */
public class Dijkstra {
    // 公交系统图
    private BusSystemGraph graph;
    // 距离映射：记录每个站点到起点的最短距离
    private Map<Busstop, Double> distances;
    // 路径映射：记录每个站点的前驱站点和边
    private Map<Busstop, PathInfo> pathInfo;
    // 已访问站点集合
    private Set<Busstop> visited;
    // 优先队列：根据距离排序的站点
    private PriorityQueue<Busstop> priorityQueue;

    /**
     * 构造函数
     * @param graph 公交系统图
     */
    public Dijkstra(BusSystemGraph graph) {
        this.graph = graph;
        this.distances = new HashMap<>();
        this.pathInfo = new HashMap<>();
        this.visited = new HashSet<>();
        this.priorityQueue = new PriorityQueue<>(Comparator.comparing(distances::get));
    }

    /**
     * 执行Dijkstra算法计算最短路径
     * @param startStop 起点站
     */
    public void execute(Busstop startStop) {
        // 初始化所有站点的距离为无穷大
        for (Map.Entry<Busstop, List<BusRouteEdge>> entry : graph.getAdjacencyList().entrySet()) {
            Busstop stop = entry.getKey();
            distances.put(stop, Double.POSITIVE_INFINITY);
        }

        // 设置起点站的距离为0
        distances.put(startStop, 0.0);
        // 起点站没有前驱
        pathInfo.put(startStop, new PathInfo(null, null));
        // 将起点站加入优先队列
        priorityQueue.add(startStop);

        // 开始执行Dijkstra算法
        while (!priorityQueue.isEmpty()) {
            // 取出距离最短的站点
            Busstop currentStop = priorityQueue.poll();

            // 如果已访问，跳过
            if (visited.contains(currentStop)) {
                continue;
            }

            // 标记为已访问
            visited.add(currentStop);

            // 遍历当前站点的所有邻接边
            List<BusRouteEdge> edges = graph.getAdjacentEdges(currentStop);
            for (BusRouteEdge edge : edges) {
                Busstop neighbor = edge.getToStop();

                // 如果邻居已访问，跳过
                if (visited.contains(neighbor)) {
                    continue;
                }

                // 计算新的距离
                double newDistance = distances.get(currentStop) + edge.getDistance();

                // 如果新距离更短，更新距离和路径信息
                if (newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    pathInfo.put(neighbor, new PathInfo(currentStop, edge));
                    priorityQueue.add(neighbor);
                }
            }
        }
    }

    /**
     * 获取到指定站点的最短距离
     * @param stop 目标站点
     * @return 最短距离
     */
    public double getDistance(Busstop stop) {
        return distances.getOrDefault(stop, Double.POSITIVE_INFINITY);
    }

    /**
     * 获取到指定站点的最短路径
     * @param endStop 目标站点
     * @return 最短路径列表
     */
    public List<Busstop> getShortestPath(Busstop endStop) {
        List<Busstop> path = new ArrayList<>();
        Busstop currentStop = endStop;

        // 从终点回溯到起点
        while (currentStop != null) {
            path.add(currentStop);
            PathInfo info = pathInfo.get(currentStop);
            currentStop = info != null ? info.getPredecessor() : null;
        }

        // 反转路径，使其从起点到终点
        Collections.reverse(path);
        return path;
    }

    /**
     * 获取最优乘车方案
     * @param endStop 目标站点
     * @return 乘车方案列表
     */
    public List<RouteSegment> getOptimalRoute(Busstop endStop) {
        List<RouteSegment> routeSegments = new ArrayList<>();
        List<Busstop> shortestPath = getShortestPath(endStop);

        // 如果路径为空或只有一个站点，返回空列表
        if (shortestPath.size() <= 1) {
            return routeSegments;
        }

        // 遍历路径中的每一段
        for (int i = 0; i < shortestPath.size() - 1; i++) {
            Busstop fromStop = shortestPath.get(i);
            Busstop toStop = shortestPath.get(i + 1);

            // 获取从fromStop到toStop的边
            List<BusRouteEdge> edges = graph.getAdjacentEdges(fromStop);
            BusRouteEdge edge = null;

            for (BusRouteEdge e : edges) {
                if (e.getToStop().equals(toStop)) {
                    edge = e;
                    break;
                }
            }

            if (edge != null) {
                // 如果是第一段或需要换乘，创建新的线路段
                if (routeSegments.isEmpty() || !isSameRoute(routeSegments.get(routeSegments.size() - 1), edge)) {
                    routeSegments.add(new RouteSegment(fromStop, toStop, edge.getRouteIds()));
                } else {
                    // 同一线路，更新终点
                    RouteSegment lastSegment = routeSegments.get(routeSegments.size() - 1);
                    lastSegment.setEndStop(toStop);
                }
            }
        }

        return routeSegments;
    }

    /**
     * 检查两个边是否属于同一线路
     * @param segment 线路段
     * @param edge 边
     * @return 是否属于同一线路
     */
    private boolean isSameRoute(RouteSegment segment, BusRouteEdge edge) {
        // 检查是否有共同的线路编号
        for (String routeId : segment.getRouteIds()) {
            if (edge.getRouteIds().contains(routeId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 路径信息类：记录前驱站点和边
     */
    private static class PathInfo {
        private Busstop predecessor;
        private BusRouteEdge edge;

        public PathInfo(Busstop predecessor, BusRouteEdge edge) {
            this.predecessor = predecessor;
            this.edge = edge;
        }

        public Busstop getPredecessor() {
            return predecessor;
        }

        public BusRouteEdge getEdge() {
            return edge;
        }
    }

    /**
     * 线路段类：记录一段连续乘坐同一线路的信息
     */
    public static class RouteSegment {
        private Busstop startStop;
        private Busstop endStop;
        private Set<String> routeIds;

        public RouteSegment(Busstop startStop, Busstop endStop, Set<String> routeIds) {
            this.startStop = startStop;
            this.endStop = endStop;
            this.routeIds = new HashSet<>(routeIds);
        }

        public Busstop getStartStop() {
            return startStop;
        }

        public Busstop getEndStop() {
            return endStop;
        }

        public void setEndStop(Busstop endStop) {
            this.endStop = endStop;
        }

        public Set<String> getRouteIds() {
            return routeIds;
        }

        @Override
        public String toString() {
            return "乘坐线路 " + String.join(", ", routeIds) + "，从 " + startStop.getName() + " 到 " + endStop.getName();
        }
    }
}
