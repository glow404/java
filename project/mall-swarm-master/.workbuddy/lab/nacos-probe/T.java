import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import java.util.Properties;

public class T {
    public static void main(String[] args) throws Exception {
        String dataId = args.length > 0 ? args[0] : "mall-admin-dev.yaml";
        String ns = args.length > 1 ? args[1] : "";
        Properties p = new Properties();
        p.put("serverAddr", "localhost:8848");
        if (!ns.isEmpty()) {
            p.put("namespace", ns);
        }
        ConfigService cs = NacosFactory.createConfigService(p);
        long t0 = System.currentTimeMillis();
        String c = cs.getConfig(dataId, "DEFAULT_GROUP", 5000);
        System.out.println("namespace=[" + ns + "] dataId=[" + dataId + "] cost=" + (System.currentTimeMillis() - t0) + "ms");
        System.out.println("CONTENT=[" + (c == null ? "NULL" : c.length() + " chars") + "]");
        if (c != null) {
            System.out.println(c.substring(0, Math.min(200, c.length())));
        }
        cs.shutDown();
    }
}
