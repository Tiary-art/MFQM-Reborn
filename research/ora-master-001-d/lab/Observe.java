import com.sun.jdi.*;
import com.sun.jdi.connect.*;
import com.sun.jdi.event.*;
import com.sun.jdi.request.*;
import java.util.*;

public class Observe {
  static Value field(ObjectReference obj, String name) {
    return obj.getValue(obj.referenceType().fieldByName(name));
  }

  public static void main(String[] args) throws Exception {
    var connector =
        Bootstrap.virtualMachineManager().attachingConnectors().stream()
            .filter(c -> c.name().equals("com.sun.jdi.SocketAttach"))
            .findFirst()
            .orElseThrow();
    var params = connector.defaultArguments();
    params.get("hostname").setValue("127.0.0.1");
    params.get("port").setValue(args[0]);
    VirtualMachine vm = connector.attach(params);
    try {
      var rm = vm.eventRequestManager();
      for (String owner :
          List.of(
              "ora.motion.RegistryProbe",
              "MoreFunQuicksandMod.main.blocks.BlockQuicksand",
              "MoreFunQuicksandMod.main.blocks.BlockSoftQuicksand")) {
        var req = rm.createClassPrepareRequest();
        req.addClassFilter(owner);
        req.enable();
      }
      int move = 0;
      System.out.println("move,block,x,y,z,posX,posY,vx,vy,vz,web");
      for (; ; ) {
        var batch = vm.eventQueue().remove(60000);
        if (batch == null) throw new IllegalStateException("timeout");
        for (var ev : batch) {
          if (ev instanceof ClassPrepareEvent prep) {
            for (var method : prep.referenceType().methods()) {
              if (Set.of("move", "pull", "func_149670_a").contains(method.name()))
                rm.createBreakpointRequest(method.location()).enable();
            }
          }
          if (ev instanceof BreakpointEvent point) {
            String method = point.location().method().name();
            if (method.equals("pull")) {
              if (move != 12) throw new IllegalStateException();
              return;
            }
            if (method.equals("move")) {
              move++;
              continue;
            }
            var values = point.thread().frame(0).getArgumentValues();
            var e = (ObjectReference) values.get(4);
            StringJoiner row = new StringJoiner(",");
            row.add("" + move).add(point.location().declaringType().name());
            for (int i = 1; i <= 3; i++) row.add(values.get(i).toString());
            for (String f :
                List.of(
                    "field_70165_t",
                    "field_70163_u",
                    "field_70159_w",
                    "field_70181_x",
                    "field_70179_y",
                    "field_70134_J")) row.add(field(e, f).toString());
            System.out.println(row);
          }
          if (ev instanceof VMDeathEvent || ev instanceof VMDisconnectEvent)
            throw new IllegalStateException("incomplete");
        }
        batch.resume();
      }
    } finally {
      vm.dispose();
    }
  }
}
