package trial;

import art.tiary.mfqm.coating.CoatingPalette;
import art.tiary.mfqm.registry.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = "r2afixture")
public class TabTrial {
  static volatile int time;

  @SubscribeEvent
  public static void server(TickEvent.PlayerTickEvent event) {
    if (!Boolean.getBoolean("tabs006")
        || event.phase != TickEvent.Phase.END
        || !(event.player instanceof ServerPlayer p)
        || p.tickCount < 90
        || p.server.isDedicatedServer()
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    if (++time != 1) return;
    p.setGameMode(GameType.CREATIVE);
    var level = p.serverLevel();
    int i = 0;
    for (String id : ModTabs.concrete()) {
      var pos = p.blockPosition().offset(i % 4, 0, i / 4);
      i++;
      level.setBlockAndUpdate(
          pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
      var block = ModBlocks.LEGACY.get(id).get();
      level.setBlockAndUpdate(pos, block.defaultBlockState());
      var state = level.getBlockState(pos);
      int key = CoatingPalette.forState(state).key(state);
      var drops = net.minecraft.world.level.block.Block.getDrops(state, level, pos, null);
      System.out.println(
          "TAB6 BLOCK "
              + id
              + " "
              + state.is(block)
              + " "
              + ModTabs.sand(state)
              + " "
              + (block.asItem() == ModItems.LEGACY.get(id).get())
              + " "
              + CoatingPalette.spec(key).state(key).is(block)
              + " "
              + drops.stream().anyMatch(s -> s.is(block.asItem()))
              + " "
              + key);
    }
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class Screen {
    static int n;

    @SubscribeEvent
    public static void client(TickEvent.ClientTickEvent event) {
      if (time < 15 || event.phase != TickEvent.Phase.END) return;
      var m = Minecraft.getInstance();
      if (m.player == null || !m.player.isCreative()) return;
      int t = n++;
      if (t == 0 || t == 65)
        m.setScreen(
            new CreativeModeInventoryScreen(m.player, m.player.connection.enabledFeatures(), true));
      if (t == 60) m.setScreen(null);
      if (t == 5 || t == 70) {
        var sorted = net.minecraftforge.common.CreativeModeTabRegistry.getSortedCreativeModeTabs();
        System.out.println(
            "TAB6 ORDER "
                + sorted.indexOf(ModTabs.CONTENT.get())
                + " "
                + sorted.indexOf(ModTabs.ART.get())
                + " "
                + sorted.indexOf(ModTabs.TOOLS.get()));
        for (var tab : CreativeModeTabs.tabs()) {
          if (tab != ModTabs.CONTENT.get()
              && tab != ModTabs.ART.get()
              && tab != ModTabs.TOOLS.get()) continue;
          System.out.println(
              "TAB6 PAGE "
                  + t
                  + " "
                  + tab.getDisplayName().getString()
                  + " "
                  + tab.getDisplayItems().size());
          for (var stack : tab.getDisplayItems()) {
            String key = ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath();
            var tag = stack.getTagElement("BlockStateTag");
            if (tag != null) key += ":" + tag.getString("depth");
            System.out.println(
                "TAB6 STACK "
                    + t
                    + " "
                    + key
                    + " "
                    + ItemStack.matches(stack, ModTabs.stack(key))
                    + " "
                    + CreativeModeTabs.searchTab().contains(stack));
          }
        }
        for (String key : ModTabs.concrete()) {
          var state = ModBlocks.LEGACY.get(key).get().defaultBlockState();
          System.out.println(
              "TAB6 MODEL "
                  + t
                  + " "
                  + key
                  + " "
                  + m.getBlockRenderer().getBlockModel(state).getParticleIcon().contents().name()
                  + " "
                  + ModTabs.stack(key).getHoverName().getString());
        }
      }
      if (t == 10 || t == 20 || t == 30 || t == 40) {
        try {
          var screen = (CreativeModeInventoryScreen) m.screen;
          var chosen =
              java.util.List.of(
                      ModTabs.CONTENT.get(),
                      ModTabs.ART.get(),
                      ModTabs.TOOLS.get(),
                      CreativeModeTabs.searchTab())
                  .get(t / 10 - 1);
          for (var field : CreativeModeInventoryScreen.class.getDeclaredFields()) {
            if (!field.getName().equals("pages")) continue;
            field.setAccessible(true);
            for (Object o : (java.util.List<?>) field.get(screen)) {
              var page = (net.minecraftforge.client.gui.CreativeTabsScreenPage) o;
              if (page.getVisibleTabs().contains(chosen)) {
                screen.setCurrentPage(page);
                break;
              }
            }
          }
          for (var method : CreativeModeInventoryScreen.class.getDeclaredMethods()) {
            if (method.getParameterCount() != 1
                || method.getParameterTypes()[0] != CreativeModeTab.class
                || method.getReturnType() != void.class) continue;
            method.setAccessible(true);
            method.invoke(screen, chosen);
            var first = screen.getMenu().getSlot(0).getItem().copy();
            screen.mouseScrolled(0, 0, -1);
            System.out.println(
                "TAB6 UI "
                    + t
                    + " "
                    + chosen.getDisplayName().getString()
                    + " "
                    + first
                    + " "
                    + screen.getMenu().getSlot(0).getItem());
          }
        } catch (Exception ex) {
          System.out.println("TAB6 FAIL " + ex);
        }
      }
      if (t > 90) m.stop();
    }
  }
}
