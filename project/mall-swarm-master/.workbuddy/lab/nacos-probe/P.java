import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * 用 nacos-client（gRPC 路径，与 Spring Cloud 客户端一致）重新发布配置，
 * 避免 v1 REST API 写入的数据在新版本 Nacos 中读取路径不一致的问题。
 */
public class P {
    public static void main(String[] args) throws Exception {
        String dataId = args[0];
        String file = args[1];
        String serverAddr = args.length > 2 ? args[2] : "localhost:8848";
        Properties p = new Properties();
        p.put("serverAddr", serverAddr);
        ConfigService cs = NacosFactory.createConfigService(p);
        String content = Files.readString(Path.of(file));
        boolean ok = cs.publishConfig(dataId, "DEFAULT_GROUP", content, "yaml");
        System.out.println("publish " + dataId + " => " + ok);
        Thread.sleep(500);
        String back = cs.getConfig(dataId, "DEFAULT_GROUP", 3000);
        System.out.println("readback => " + (back == null ? "NULL" : back.length() + " chars"));
        cs.shutDown();
    }
}
