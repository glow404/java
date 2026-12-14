import com.alibaba.cloud.nacos.parser.NacosDataParserHandler;
import org.springframework.core.env.PropertySource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** 直接用 Nacos 自己的解析器解析配置内容，定位哪一行导致解析失败 */
public class NP {
    public static void main(String[] args) throws Exception {
        for (String f : args) {
            String content = Files.readString(Path.of(f));
            try {
                List<PropertySource<?>> list = NacosDataParserHandler.getInstance()
                        .parseNacosData(f, content, "yaml");
                System.out.println("OK   " + f + " -> sources=" + list.size() + " keys=" + list.get(0).getSource());
            } catch (Throwable t) {
                System.out.println("FAIL " + f + " -> " + t.getClass().getName() + ": " + t.getMessage());
            }
        }
    }
}
