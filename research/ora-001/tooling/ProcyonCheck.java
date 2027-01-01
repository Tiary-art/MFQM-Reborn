import com.strobel.assembler.metadata.JarTypeLoader;
import com.strobel.decompiler.*;
import java.io.*;
import java.nio.file.*;
import java.util.jar.JarFile;

/** Targeted independent high-level output. Paths are the original internal class names. */
public class ProcyonCheck {
    public static void main(String[] args) throws Exception {
        try(JarFile jar=new JarFile(args[0])) {
            DecompilerSettings settings=DecompilerSettings.javaDefaults();
            settings.setTypeLoader(new JarTypeLoader(jar));
            for(int i=2;i<args.length;i++) {
                Path target=Paths.get(args[1],args[i]+".java");
                Files.createDirectories(target.getParent());
                try(Writer writer=Files.newBufferedWriter(target)) {
                    Decompiler.decompile(args[i],new PlainTextOutput(writer),settings);
                    System.out.println("WROTE "+args[i]);
                }
            }
        }
    }
}
