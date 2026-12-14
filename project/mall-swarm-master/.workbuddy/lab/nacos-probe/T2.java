import com.alibaba.cloud.nacos.NacosConfigManager;
import com.alibaba.cloud.nacos.NacosConfigProperties;
import com.alibaba.nacos.api.config.ConfigService;

public class T2 {
    public static void main(String[] args) throws Exception {
        NacosConfigProperties p = new NacosConfigProperties();
        p.setServerAddr("localhost:8848");
        p.setFileExtension("yaml");
        p.setTimeout(5000);
        NacosConfigManager mgr = new NacosConfigManager(p);
        ConfigService cs = mgr.getConfigService();
        System.out.println("configService = " + cs);
        try {
            String c = cs.getConfig("mall-admin-dev.yaml", "DEFAULT_GROUP", 5000);
            System.out.println("RESULT=[" + (c == null ? "NULL" : c.length() + " chars") + "]");
        } catch (Throwable e) {
            System.out.println("EXCEPTION: " + e.getClass().getName() + " : " + e.getMessage());
            e.printStackTrace(System.out);
        }
    }
}
