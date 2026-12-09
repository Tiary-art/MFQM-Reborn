import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.benf.cfr.reader.api.*;

/** Run each class independently so a mapped overload has an unambiguous owner. */
public class CfrIndex {
    public static void main(String[] args) throws Exception {
        Path directory=Paths.get(args[0]), output=Paths.get(args[1]);
        for (String owner:Files.readAllLines(Paths.get(args[2]))) {
            Path source=output.resolve(owner+".java");
            Files.createDirectories(source.getParent());
            List<String> rows=new ArrayList<>();
            OutputSinkFactory factory=new OutputSinkFactory() {
                public List<SinkClass> getSupportedSinks(SinkType type, Collection<SinkClass> available) {
                    if(type==SinkType.LINENUMBER && available.contains(SinkClass.LINE_NUMBER_MAPPING))
                        return Collections.singletonList(SinkClass.LINE_NUMBER_MAPPING);
                    return Collections.singletonList(SinkClass.STRING);
                }
                public <T> Sink<T> getSink(SinkType type,SinkClass cls) {
                    return value -> {
                        try {
                            if(type==SinkType.JAVA) Files.write(source,value.toString().getBytes(StandardCharsets.UTF_8));
                            else if(type==SinkType.LINENUMBER) {
                                SinkReturns.LineNumberMapping map=(SinkReturns.LineNumberMapping)value;
                                rows.add(owner+"\t"+map.methodName()+"\t"+map.methodDescriptor()+"\t"+map.getMappings());
                            } else if(type!=SinkType.PROGRESS) System.out.println(owner+" "+type+" "+value);
                        } catch(Exception ex) {throw new RuntimeException(ex);}
                    };
                }
            };
            Map<String,String> options=new HashMap<>();
            options.put("trackbytecodeloc","true"); options.put("innerclasses","false");
            options.put("hidebridgemethods","false"); options.put("removeboilerplate","false");
            new CfrDriver.Builder().withOptions(options).withOutputSink(factory).build()
                .analyse(Collections.singletonList(directory.resolve(owner+".class").toString()));
            Files.write(output.resolve(owner+".map"),rows,StandardCharsets.UTF_8);
        }
    }
}
