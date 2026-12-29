package dev009r5;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.*;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge liquid tops do not use blockstate models. Supply quarter turns in memory, frame by frame. */
@Mod.EventBusSubscriber(modid="mfqm", bus=Mod.EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class NatureSprites extends AbstractPackResources {
    private static final PackType CLIENT = PackType.CLIENT_RESOURCES;
    private static final String NS = "mfqm";
    private final Map<ResourceLocation,IoSupplier<InputStream>> files = new HashMap<>();
    private static final ResourceLocation WATER = new ResourceLocation("minecraft","block/water_still");

    public static ResourceLocation still(String id, ResourceLocation base, BlockPos pos) {
        if (pos == null || id.equals("liquid_chocolate")) return base;
        int turn = (int)(net.minecraft.util.Mth.getSeed(pos) & 3);
        return turn == 0 ? base : rotated(base,turn);
    }

    private static ResourceLocation rotated(ResourceLocation base,int turn) {
        return new ResourceLocation(NS,"block/r95/" + base.getNamespace() + "/" + base.getPath() + "_" + turn);
    }

    @SubscribeEvent public static void packs(AddPackFindersEvent event) {
        if (event.getPackType()!=CLIENT) return;
        event.addRepositorySource(out -> out.accept(Pack.readMetaAndCreate("mfqm_r95",Component.literal("MFQM Nature"),
                true,NatureSprites::new,CLIENT,Pack.Position.BOTTOM,PackSource.BUILT_IN)));
    }

    private NatureSprites(String name) {
        super(name,true);
        add(WATER);
        try(var in=NatureSprites.class.getResourceAsStream("/assets/mfqm/original_texture_bindings.json")) {
            if(in!=null) {
                var fluids=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8))
                        .getAsJsonObject().getAsJsonObject("fluids");
                for(var entry:fluids.entrySet()) if(!entry.getKey().equals("liquid_chocolate"))
                    add(new ResourceLocation(entry.getValue().getAsJsonObject().get("still").getAsString()));
            }
        } catch(IOException ex) { throw new UncheckedIOException(ex); }
    }

    private void add(ResourceLocation base) {
        String path="textures/"+base.getPath()+".png";
        for(int i=1;i<4;i++) {
            int turn=i;
            String target="textures/"+rotated(base,i).getPath()+".png";
            files.put(new ResourceLocation(NS,target),()->{
                try(var in=open(base,path); var src=NativeImage.read(in);
                    var dst=new NativeImage(src.getWidth(),src.getHeight(),false)) {
                    int n=src.getWidth();
                    if(src.getHeight()%n!=0) return open(base,path);
                    for(int frame=0;frame<src.getHeight();frame+=n)
                        for(int y=0;y<n;y++) for(int x=0;x<n;x++){
                            int a=x,b=y;
                            for(int r=0;r<turn;r++){ int next=n-1-b; b=a; a=next; }
                            dst.setPixelRGBA(a,frame+b,src.getPixelRGBA(x,frame+y));
                        }
                    return new ByteArrayInputStream(dst.asByteArray());
                }
            });
            if(base.equals(WATER) || NatureSprites.class.getResource("/assets/mfqm/"+path+".mcmeta")!=null)
                files.put(new ResourceLocation(NS,target+".mcmeta"),()->open(base,path+".mcmeta"));
        }
    }

    private static InputStream open(ResourceLocation base,String path) throws IOException {
        if(base.equals(WATER)) return Minecraft.getInstance().getVanillaPackResources()
                .getResource(CLIENT,new ResourceLocation("minecraft",path)).get();
        return NatureSprites.class.getResourceAsStream("/assets/"+base.getNamespace()+"/"+path);
    }
    @Override public IoSupplier<InputStream> getRootResource(String... parts) {
        if(parts.length!=1 || !parts[0].equals("pack.mcmeta")) return null;
        return ()->new ByteArrayInputStream("{\"pack\":{\"description\":\"MFQM Nature\",\"pack_format\":15}}".getBytes(StandardCharsets.UTF_8));
    }
    @Override public IoSupplier<InputStream> getResource(PackType type,ResourceLocation id) {
        return type==CLIENT ? files.get(id) : null;
    }
    @Override public void listResources(PackType type,String ns,String path,PackResources.ResourceOutput out) {
        if(type==CLIENT && NS.equals(ns)) files.forEach((id,s)->{if(id.getPath().startsWith(path+"/")) out.accept(id,s);});
    }
    @Override public Set<String> getNamespaces(PackType type){return type==CLIENT?Set.of(NS):Set.of();}
    @Override public void close(){}
}
