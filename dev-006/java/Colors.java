package dev006;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class Colors {
  public static final List<String> IDS;

  static {
    try (var reader =
        new BufferedReader(
            new InputStreamReader(
                Objects.requireNonNull(Colors.class.getResourceAsStream("/data/mfqm/tabs006.csv")),
                StandardCharsets.UTF_8))) {
      IDS =
          reader.lines().filter(l -> l.endsWith(",MODERNIZED")).map(l -> l.split(",")[1]).toList();
      if (IDS.size() != 16) throw new IllegalStateException("color count");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
