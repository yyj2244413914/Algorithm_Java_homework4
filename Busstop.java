import java.util.Objects;

/**
 * 公交站点类（图的顶点）
 * 用于存储公交站点的基本信息，包括名称和唯一标识
 */
public class Busstop {
    // 站点名称（例如："火车站"、"市政府"）
    private String name;      
    // 站点顺序编号/唯一标识（用于区分不同站点，也作为距离矩阵的索引）
    private int sequence;     

    /**
     * 构造函数：创建公交站点对象
     * @param name 站点名称
     * @param sequence 站点唯一标识/顺序编号
     */
    public Busstop(String name, int sequence) {
        this.name = name;
        this.sequence = sequence;
    }


    // Getter方法：获取站点名称
    public String getName() { return name; }
    // Setter方法：设置站点名称
    public void setName(String name) { this.name = name; }
    // Getter方法：获取站点编号
    public int getSequence() { return sequence; }
    // Setter方法：设置站点编号
    public void setSequence(int sequence) { this.sequence = sequence; }

    /**
     * 重写toString方法：自定义对象的字符串表示形式
     * 方便打印输出站点信息
     */
    @Override
    public String toString() {
        return "[" + sequence + "]" + name; // 格式：[编号]名称
    }

    /**
     * 重写equals方法：定义两个Busstop对象相等的规则
     * 根据业务需求，只要sequence（唯一标识）相同，就认为是同一个站点
     */
    @Override
    public boolean equals(Object o) {
        // 1. 如果是同一个对象的引用，直接返回true
        if (this == o) return true;
        
        // 2. 如果传入的对象是null，或者类型不同，返回false
        if (o == null || getClass() != o.getClass()) return false;
        
        // 3. 将Object类型转换为Busstop类型
        Busstop busstop = (Busstop) o;
        
        // 4. 核心判断：只要sequence相同，就认为两个站点对象相等
        return sequence == busstop.sequence;
    }

    /**
     * 重写hashCode方法：生成对象的哈希码
     * 与equals方法保持一致，确保相等的对象有相同的哈希码
     * 这样对象才能正确地在HashMap、HashSet等集合中使用
     */
    @Override
    public int hashCode() {
        // 使用sequence计算哈希码（因为equals只比较sequence）
        return Objects.hash(sequence);
    }
}