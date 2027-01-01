package art.tiary.mfqm.coating;

import art.tiary.mfqm.client.coating.PixelSkin;
import art.tiary.mfqm.physics.SinkConfig;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod.EventBusSubscriber(modid = "mfqm")
public final class PixelPackets {
  private static final String KEY = CoatingSave.KEY;
  public static final SimpleChannel CHANNEL =
      NetworkRegistry.newSimpleChannel(
          new ResourceLocation("mfqm", "pixel_coating"),
          () -> "2",
          PixelPackets::compatible,
          PixelPackets::compatible);

  private static boolean compatible(String v) {
    return v.equals("2")
        || NetworkRegistry.ABSENT.version().equals(v)
        || NetworkRegistry.ACCEPTVANILLA.equals(v);
  }

  public record Touch(int index, BlockPos pos, int packed) {
    public Vec3 point() {
      return new Vec3(
          pos.getX() + ((packed & 255) + .5) / 256,
          pos.getY() + ((packed >> 8 & 255) + .5) / 256,
          pos.getZ() + ((packed >> 16 & 255) + .5) / 256);
    }

    public static Touch make(int i, BlockPos pos, Vec3 v) {
      return new Touch(
          i,
          pos,
          (int) ((v.x - pos.getX()) * 256)
              | (int) ((v.y - pos.getY()) * 256) << 8
              | (int) ((v.z - pos.getZ()) * 256) << 16);
    }
  }

  public record Proposal(boolean slim, List<Touch> hits) {}

  public record Update(UUID owner, boolean slim, boolean reset, int[] values) {}

  private static final Map<ServerPlayer, Integer> last = new WeakHashMap<>();
  private static final Map<ServerPlayer, Set<ServerPlayer>> tracking = new WeakHashMap<>();

  @SubscribeEvent
  public static void started(net.minecraftforge.event.server.ServerStartedEvent e) {
    var all = CoatingPalette.entries();
    var fallback =
        all.stream().filter(CoatingPalette.Spec::fallback).map(s -> s.id().toString()).toList();
    art.tiary.mfqm.MfqmReborn.LOGGER.info(
        "Pixel coating V2: {} families, {} direct conditional calls; user fallback enabled={}"
            + " list={}",
        all.size(),
        all.size() - fallback.size(),
        SinkConfig.includeUnconfirmed(),
        fallback);
  }

  public static void register() {
    CHANNEL.registerMessage(
        0,
        Proposal.class,
        (p, b) -> {
          b.writeBoolean(p.slim);
          b.writeVarInt(p.hits.size());
          for (var t : p.hits) {
            b.writeShort(t.index);
            b.writeBlockPos(t.pos);
            b.writeMedium(t.packed);
          }
        },
        b -> {
          boolean slim = b.readBoolean();
          int n = b.readVarInt();
          if (n < 0 || n > MudContact.SIZE) throw new IllegalArgumentException("coating count");
          var hits = new ArrayList<Touch>(n);
          for (int i = 0; i < n; i++)
            hits.add(new Touch(b.readUnsignedShort(), b.readBlockPos(), b.readUnsignedMedium()));
          return new Proposal(slim, hits);
        },
        (p, s) -> {
          var c = s.get();
          c.enqueueWork(() -> apply(c.getSender(), p));
          c.setPacketHandled(true);
        },
        Optional.of(NetworkDirection.PLAY_TO_SERVER));
    CHANNEL.registerMessage(
        1,
        Update.class,
        (p, b) -> {
          b.writeUUID(p.owner);
          b.writeBoolean(p.slim);
          b.writeBoolean(p.reset);
          b.writeVarIntArray(p.values);
        },
        b ->
            new Update(
                b.readUUID(), b.readBoolean(), b.readBoolean(), b.readVarIntArray(MudContact.SIZE)),
        (p, s) -> {
          var c = s.get();
          c.enqueueWork(() -> PixelSkin.receive(p));
          c.setPacketHandled(true);
        },
        Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  }

  private static int[] read(ServerPlayer p, boolean slim) {
    var tag = CoatingSave.migrate(p.getPersistentData());
    int[] data = tag.getIntArray(slim ? "slim" : "classic");
    return data.length == MudContact.SIZE ? data : new int[MudContact.SIZE];
  }

  private static void send(ServerPlayer to, Update p) {
    if (CHANNEL.isRemotePresent(to.connection.connection))
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> to), p);
  }

  private static void apply(ServerPlayer owner, Proposal packet) {
    if (owner == null || !SinkConfig.pixelMud() || owner.isSpectator() || packet.hits.isEmpty())
      return;
    if (Objects.equals(last.put(owner, owner.tickCount), owner.tickCount)) return;
    int[] data = read(owner, packet.slim);
    var delta = new ArrayList<Integer>();
    var seen = new BitSet(MudContact.SIZE);
    var cells = new HashMap<BlockPos, MudContact.Cell>();
    // Only this sender, loaded blocks intersecting a bounded pose envelope; derive all material
    // samples on server.
    var bounds = owner.getBoundingBox().inflate(1.25, 1.25, 1.25);
    for (var t : packet.hits) {
      if (!MudContact.validUV(t.index, packet.slim)
          || seen.get(t.index)
          || !bounds.contains(t.point())) continue;
      seen.set(t.index);
      var cell = cells.computeIfAbsent(t.pos, pos -> MudContact.cell(owner.level(), pos));
      if (cell == null || !cell.permits(owner.getEyeY(), t.pos)) continue;
      int value = cell.at(t.point(), t.pos);
      if (value < 0 || data[t.index] == value || value > 0 && data[t.index] != 0) continue;
      data[t.index] = value;
      delta.add(t.index << 20 | value);
    }
    if (delta.isEmpty()) return;
    var tag = owner.getPersistentData().getCompound(KEY);
    tag.putIntArray(packet.slim ? "slim" : "classic", data);
    owner.getPersistentData().put(KEY, tag);
    var message =
        new Update(
            owner.getUUID(),
            packet.slim,
            false,
            delta.stream().mapToInt(Integer::intValue).toArray());
    send(owner, message);
    for (var watcher : tracking.getOrDefault(owner, Set.of())) send(watcher, message);
  }

  private static void snapshot(ServerPlayer owner, ServerPlayer viewer) {
    if (!SinkConfig.pixelMud()) return;
    for (boolean slim : new boolean[] {false, true}) {
      int[] values = read(owner, slim);
      var packed = new ArrayList<Integer>();
      for (int i = 0; i < values.length; i++) if (values[i] != 0) packed.add(i << 20 | values[i]);
      send(
          viewer,
          new Update(
              owner.getUUID(), slim, true, packed.stream().mapToInt(Integer::intValue).toArray()));
    }
  }

  @SubscribeEvent
  public static void start(PlayerEvent.StartTracking e) {
    if (e.getEntity() instanceof ServerPlayer viewer
        && e.getTarget() instanceof ServerPlayer owner) {
      tracking.computeIfAbsent(owner, k -> new HashSet<>()).add(viewer);
      snapshot(owner, viewer);
    }
  }

  @SubscribeEvent
  public static void stop(PlayerEvent.StopTracking e) {
    if (e.getTarget() instanceof ServerPlayer owner && tracking.containsKey(owner))
      tracking.get(owner).remove(e.getEntity());
  }

  @SubscribeEvent
  public static void quit(PlayerEvent.PlayerLoggedOutEvent e) {
    tracking.remove(e.getEntity());
    tracking.values().forEach(s -> s.remove(e.getEntity()));
    last.remove(e.getEntity());
  }

  @SubscribeEvent
  public static void login(PlayerEvent.PlayerLoggedInEvent e) {
    if (e.getEntity() instanceof ServerPlayer p) snapshot(p, p);
  }

  @SubscribeEvent
  public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
    if (e.getEntity() instanceof ServerPlayer p) snapshot(p, p);
  }

  @SubscribeEvent
  public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
    if (e.getEntity() instanceof ServerPlayer p) snapshot(p, p);
  }

  @SubscribeEvent
  public static void clone(PlayerEvent.Clone e) {
    var old = e.getOriginal().getPersistentData();
    if (old.contains("mfqmPixelCoatingV1"))
      e.getEntity()
          .getPersistentData()
          .put("mfqmPixelCoatingV1", old.getCompound("mfqmPixelCoatingV1").copy());
    if (old.contains(KEY)) e.getEntity().getPersistentData().put(KEY, old.getCompound(KEY).copy());
  }
}
