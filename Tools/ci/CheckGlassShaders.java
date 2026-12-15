import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/** Compile the actual AGSL on Android even when the emulator's power profile disables blur. */
public final class CheckGlassShaders {
    public static void main(String[] paths) throws Exception {
        for (String path : paths) {
            String source = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
            RuntimeShader shader = new RuntimeShader(source);
            RenderEffect.createRuntimeShaderEffect(shader, "img");
            System.out.println("Compiled " + path);
        }
    }
}
