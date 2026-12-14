import dev004.Still;
import java.nio.file.*;
import java.util.*;

public class Replay {
  public static void main(String[] args) throws Exception {
    int checked = 0, skipped = 0, mismatches = 0;
    Map<String,Double> measured = new HashMap<>();
    for (String row : Files.readAllLines(Path.of("trajectory.csv"))) {
      String[] t = row.split(",");
      if (t[1].equals("client") && t[0].startsWith("A") && t[7].equals("stop") && !t[12].isEmpty())
        measured.put(t[0] + "/" + t[5], Double.parseDouble(t[12]));
    }
    int next = 0, different = 0;
    var rows = Files.readAllLines(Path.of("idle.csv"));
    for (String line : rows.subList(1, rows.size())) {
      String[] r = line.split(",");
      String material = r[3].replace("SoftQuicksand", "soft_quicksand").toLowerCase(Locale.ROOT);
      Still result = Still.step(material, Double.parseDouble(r[4]), 0, Long.parseLong(r[2]) - 1);
      if (result == null) {
        skipped++;
        continue;
      }
      double vy = (result.afterCallback() - .08) * (double) .98f;
      if (Math.abs(vy - Double.parseDouble(r[5])) > 1e-9) {
        System.out.println("mismatch " + line + " simulated=" + vy);
        mismatches++;
      }
      Double dy = measured.get(r[0] + "/" + (Integer.parseInt(r[1]) + 1));
      if (dy != null) {
        next++;
        if (Math.abs(result.next() - dy) > 1e-9) {
          different++;
          System.out.println("next step " + r[0] + "/" + r[1] + " " + material
              + " expected=" + dy + " simulated=" + result.next());
        }
      }
      checked++;
    }
    System.out.println("Stationary velocity only: checked=" + checked + " unsupported=" + skipped + " mismatches=" + mismatches);
    System.out.println("Following displacement: checked=" + next + " mismatches=" + different);
    if (checked != 343 || skipped != 35 || mismatches > 0 || next != checked || different != 0) throw new AssertionError();
  }
}
