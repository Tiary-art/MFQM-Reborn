import com.sun.jdi.*;
import com.sun.jdi.connect.*;
import com.sun.jdi.event.*;
import com.sun.jdi.request.*;
import java.util.*;

/** First non-nested call of each named method. Collect offsets until the original return. */
public class Observe {
    public static void main(String[] args) throws Exception {
        var connector=Bootstrap.virtualMachineManager().attachingConnectors().stream()
            .filter(c->c.name().equals("com.sun.jdi.SocketAttach")).findFirst().orElseThrow();
        var params=connector.defaultArguments();
        params.get("hostname").setValue("127.0.0.1");params.get("port").setValue(args[0]);
        VirtualMachine vm=connector.attach(params);
        try {
            var requests=vm.eventRequestManager();
            var prepare=requests.createClassPrepareRequest();
            prepare.addClassFilter("MoreFunQuicksandMod.main.MFQM");prepare.enable();
            Set<String> names=Set.of("CanBeMudTentacles","SpawnMudTentacles","HandleMudTentacles");
            Set<String> done=new HashSet<>();
            StepRequest step=null;
            Method active=null;
            while(done.size()<names.size()){
                var batch=vm.eventQueue().remove(90000);
                if(batch==null) throw new IllegalStateException("No events");
                for(var e:batch){
                    if(e instanceof ClassPrepareEvent ready){
                        for(var m:ready.referenceType().methods()) if(names.contains(m.name())){
                            System.out.println("BYTES "+m.name()+m.signature()+" "+Base64.getEncoder().encodeToString(m.bytecodes()));
                            requests.createBreakpointRequest(m.location()).enable();
                        }
                        prepare.disable();
                    }
                    if(e instanceof BreakpointEvent hit && active==null){
                        active=hit.location().method();
                        hit.request().disable();step=requests.createStepRequest(hit.thread(),StepRequest.STEP_MIN,StepRequest.STEP_OVER);
                        step.enable();System.out.println("PC "+active.name()+" "+hit.location().codeIndex());
                    } else if(e instanceof StepEvent event && event.location().method().equals(active)){
                        int pc=Math.toIntExact(event.location().codeIndex());
                        System.out.println("PC "+active.name()+" "+pc);
                        int op=active.bytecodes()[pc]&255;
                        if(op>=172 && op<=177){
                            done.add(active.name());requests.deleteEventRequest(step);active=null;
                        }
                    } else if(e instanceof VMDisconnectEvent || e instanceof VMDeathEvent){
                        throw new IllegalStateException("Game exited before trace");
                    }
                }
                batch.resume();
            }
            System.out.println("TRACE_COMPLETE");
        } finally {vm.dispose();}
    }
}
