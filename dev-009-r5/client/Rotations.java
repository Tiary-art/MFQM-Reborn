package trial;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture",value=Dist.CLIENT)
public final class Rotations {
    static boolean done;
    @SubscribeEvent public static void client(TickEvent.ClientTickEvent e) {
        var m=Minecraft.getInstance();
        if(done || !Boolean.getBoolean("trial95") || e.phase!=TickEvent.Phase.END || m.player==null || m.player.tickCount<45) return;
        done=true;
        try {
            for(var ent: ModBlocks.LEGACY.entrySet()) {
                var state=ent.getValue().get().defaultBlockState();
                if(state.getFluidState().isEmpty() && !java.util.Set.of("morass","mire","honeycomb","larvae").contains(ent.getKey())) continue;
                var results=new java.util.TreeSet<String>();
                for(int i=0;i<128;i++) {
                    var pos=m.player.blockPosition().east(i);
                    if(!state.getFluidState().isEmpty()){
                        var sprite=ForgeHooksClient.getFluidSprites(m.level,pos,state.getFluidState())[0];
                        results.add(sprite.contents().name().toString());
                    } else {
                        var model=m.getBlockRenderer().getBlockModel(state);
                        var quads=model.getQuads(state,Direction.UP,RandomSource.create(state.getSeed(pos)));
                        if(!quads.isEmpty()) results.add(Integer.toHexString(java.util.Arrays.hashCode(quads.get(0).getVertices())));
                    }
                }
                System.out.println("ROT95|"+ent.getKey()+"|"+results.size()+"|"+results);
            }
        } finally { m.stop(); }
    }
}
