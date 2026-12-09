import com.sun.jdi.*;
import com.sun.jdi.connect.*;
import com.sun.jdi.event.*;
import com.sun.jdi.request.*;
import java.nio.file.*;
import java.util.*;

/** Read-only JDI observation of the first execution of a single collision method. */
public class BranchWatch {
    static final String OWNER="MoreFunQuicksandMod.main.blocks.BlockMorass";
    static final String METHOD="func_149668_a";
    static final String DESC="(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;";
    public static void main(String[] args) throws Exception {
        AttachingConnector connector=Bootstrap.virtualMachineManager().attachingConnectors().stream()
            .filter(c->c.name().equals("com.sun.jdi.SocketAttach")).findFirst().get();
        var options=connector.defaultArguments();
        options.get("hostname").setValue("127.0.0.1");
        options.get("port").setValue(args[0]);
        VirtualMachine vm=connector.attach(options);
        var manager=vm.eventRequestManager();
        var prepared=manager.createClassPrepareRequest();prepared.addClassFilter(OWNER);prepared.enable();
        StepRequest steps=null;
        try {
            while(true){
                EventSet batch=vm.eventQueue().remove(120000);
                if(batch==null) throw new IllegalStateException("Method not reached");
                boolean finished=false;
                for(Event event:batch){
                    if(event instanceof ClassPrepareEvent ready){
                        var method=ready.referenceType().methodsByName(METHOD,DESC).get(0);
                        System.out.println("RUNTIME_BYTES "+Base64.getEncoder().encodeToString(method.bytecodes()));
                        manager.createBreakpointRequest(method.location()).enable();
                        prepared.disable();
                    }else if(event instanceof BreakpointEvent hit){
                        hit.request().disable();
                        System.out.println("PC "+hit.location().codeIndex());
                        steps=manager.createStepRequest(hit.thread(),StepRequest.STEP_MIN,StepRequest.STEP_OVER);
                        steps.enable();
                    }else if(event instanceof StepEvent step){
                        var at=step.location();
                        if(at.declaringType().name().equals(OWNER)&&at.method().name().equals(METHOD)&&at.method().signature().equals(DESC))
                            System.out.println("PC "+at.codeIndex());
                        else {steps.disable();finished=true;}
                    }else if(event instanceof VMDeathEvent || event instanceof VMDisconnectEvent)
                        throw new IllegalStateException("VM exited before sample");
                }
                batch.resume();
                if(finished){System.out.println("TRACE_COMPLETE");break;}
            }
        }finally{vm.dispose();}
    }
}
