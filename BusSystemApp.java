import java.util.Scanner;

public class BusSystemApp {
    /**
     * 主方法，提供交互式菜单选择三个功能
     */
    public static void main(String[] args) {
        String filePath = "xi_an_bus_lines.txt";
        
        // 创建TxttToGraph实例
        TxttToGraph txttToGraph = new TxttToGraph();
        
        // 加载公交线路数据并构建图
        System.out.println("正在加载公交线路数据...");
        BusSystemGraph graph = txttToGraph.loadFromFile(filePath);
        
        // 创建GraphOperation实例
        GraphOperation graphOperation = new GraphOperation();
        
        // 创建Scanner对象用于读取用户输入
        Scanner scanner = new Scanner(System.in);
        int choice;
        
        // 循环菜单
        do {
            // 显示菜单
            System.out.println("\n=== 公交系统查询工具 ===");
            System.out.println("1. 打印线路的所有站点");
            System.out.println("2. 打印站点的所有线路");
            System.out.println("3. 最优乘车方案");
            System.out.println("0. 退出程序");
            System.out.print("请输入您的选择(0-3): ");
            
            // 读取用户输入
            choice = scanner.nextInt();
            scanner.nextLine(); // 读取换行符
            
            // 根据用户选择执行相应的功能
            switch (choice) {
                case 1:
                    // 打印线路的所有站点
                    System.out.print("请输入线路号: ");
                    int route = scanner.nextInt();
                    scanner.nextLine(); // 读取换行符
                    graphOperation.printRoute(graph, route);
                    break;
                case 2:
                    // 打印站点的所有线路
                    System.out.print("请输入站点名称: ");
                    String stopName = scanner.nextLine();
                    Busstop stop = txttToGraph.getStop(stopName);
                    if (stop != null) {
                        graphOperation.printStops(graph, stop);
                    } else {
                        System.out.println("未找到站点: " + stopName);
                    }
                    break;
                case 3:
                    // 最优乘车方案
                    System.out.print("请输入起点站点名称: ");
                    String fromStopName = scanner.nextLine();
                    System.out.print("请输入终点站点名称: ");
                    String toStopName = scanner.nextLine();
                    
                    Busstop fromStop = txttToGraph.getStop(fromStopName);
                    Busstop toStop = txttToGraph.getStop(toStopName);
                    
                    if (fromStop != null && toStop != null) {
                        graphOperation.printOptimalRoute(graph, fromStop, toStop);
                    } else {
                        if (fromStop == null) {
                            System.out.println("未找到起点站点: " + fromStopName);
                        }
                        if (toStop == null) {
                            System.out.println("未找到终点站点: " + toStopName);
                        }
                    }
                    break;
                case 0:
                    // 退出程序
                    System.out.println("感谢使用公交系统查询工具，再见！");
                    break;
                default:
                    // 无效选择
                    System.out.println("无效的选择，请输入0-3之间的数字。");
                    break;
            }
        } while (choice != 0);
        
        // 关闭Scanner
        scanner.close();
    }
}
