import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.FileSystemResource;
import java.io.File;
import java.util.List;
import org.springframework.core.env.PropertySource;

public class Y {
    public static void main(String[] args) throws Exception {
        for (String path : args) {
            System.out.println("=== " + path + " ===");
            try {
                List<PropertySource<?>> list = new YamlPropertySourceLoader()
                        .load("probe", new FileSystemResource(new File(path)));
                System.out.println("PARSE OK, property sources = " + list.size());
                for (PropertySource<?> ps : list) {
                    System.out.println("  keys: " + ps.getSource());
                }
            } catch (Throwable t) {
                System.out.println("PARSE FAIL: " + t.getClass().getName() + " : " + t.getMessage());
            }
        }
    }
}
