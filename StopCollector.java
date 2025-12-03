import java.io.*;
import java.util.*;

/**
 * 负责第一遍扫描文件，收集所有站点并生成固定的距离矩阵
 */
public class StopCollector {
    // 用于存储所有站点的映射，键是站点名称，值是站点对象
    private Map<String, Busstop> stopMap;
    // 站点顺序计数器
    private int stopCounter;
    // 距离矩阵
    private int[][] distanceMatrix;
    // 站点列表
    private List<Busstop> stopsList;
    
    /**
     * 构造函数
     */
    public StopCollector() {
        this.stopMap = new HashMap<>();
        this.stopCounter = 1;
    }
    
    /**
     * 第一遍扫描文件，收集所有站点
     * @param filePath 公交线路文本文件路径
     */
    public void collectStops(String filePath) {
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
                    // 处理站点行，提取站点名称
                    String stopsPart = line.split("：")[1];
                    String[] stops = stopsPart.split("、");
                    
                    // 添加所有站点到映射中
                    for (String stopName : stops) {
                        if (!stopMap.containsKey(stopName)) {
                            stopMap.put(stopName, new Busstop(stopName, stopCounter++));
                        }
                    }
                }
            }
            
            System.out.println("第一遍扫描完成：收集到 " + stopMap.size() + " 个站点");
            
            // 将站点转换为列表
            stopsList = new ArrayList<>(stopMap.values());
            
            // 重新分配连续的编号（1, 2, 3, ...）
            for (int i = 0; i < stopsList.size(); i++) {
                stopsList.get(i).setSequence(i + 1);
            }
            
            // 更新stopMap中的编号
            for (Busstop stop : stopsList) {
                stopMap.put(stop.getName(), stop);
            }
            
            // 生成固定的距离矩阵
            generateFixedDistanceMatrix();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 生成固定的距离矩阵（使用固定种子确保每次生成结果相同）
     */
    private void generateFixedDistanceMatrix() {
        int size = stopsList.size();
        distanceMatrix = new int[size][size];
        
        // 使用固定的随机数种子，确保每次生成的距离矩阵相同
        Random random = new Random(42); // 使用种子42
        
        // 填充距离矩阵（考虑对称性，i到j的距离等于j到i的距离）
        for (int i = 0; i < size; i++) {
            distanceMatrix[i][i] = 0; // 站点到自身的距离为0
            
            for (int j = i + 1; j < size; j++) {
                // 生成500-800之间的随机整数（包括500和800）
                int distance = random.nextInt(301) + 500;
                
                // 设置距离（利用矩阵对称性）
                distanceMatrix[i][j] = distance;
                distanceMatrix[j][i] = distance;
            }
        }
        
        System.out.println("距离矩阵生成完成，尺寸：" + size + "x" + size);
    }
    
    /**
     * 将距离矩阵保存到文件
     * @param filePath 保存文件路径
     */
    public void saveDistanceMatrix(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            int size = stopsList.size();
            // 设置每个数值的固定宽度
            final int COLUMN_WIDTH = 6;
            
            // 1. 写入矩阵横纵轴标记（第一行是列编号）
            writer.printf("%" + COLUMN_WIDTH + "s", ""); // 左上角空格
            for (int j = 0; j < size; j++) {
                writer.printf("%" + COLUMN_WIDTH + "d", stopsList.get(j).getSequence());
            }
            writer.println();
            writer.printf("       ");
            for(int j=0;j<size;j++){
                writer.printf("======");
            }
            writer.println();
            // 2. 写入距离矩阵数据（每行开头是行编号）
            for (int i = 0; i < size; i++) {
                // 写入行编号
                writer.printf("%" + COLUMN_WIDTH + "d||", stopsList.get(i).getSequence());
                // 写入距离数据
                for (int j = 0; j < size; j++) {
                    writer.printf("%" + COLUMN_WIDTH + "d", distanceMatrix[i][j]);
                }
                writer.println();
            }
            
            // 3. 矩阵下面写出每个站点名称和编号
            writer.println(); // 空行分隔
            writer.println("站点名称与编号对应表：");
            for (Busstop stop : stopsList) {
                writer.println(stop.getSequence() + "," + stop.getName());
            }
            
            System.out.println("距离矩阵已保存到文件：" + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    

    
    /**
     * 获取所有站点的映射
     * @return 站点映射
     */
    public Map<String, Busstop> getStopMap() {
        return stopMap;
    }
    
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
    
    /**
     * 获取指定名称的站点对象
     * @param stopName 站点名称
     * @return 站点对象，如果不存在返回null
     */
    public Busstop getStop(String stopName) {
        return stopMap.get(stopName);
    }
}