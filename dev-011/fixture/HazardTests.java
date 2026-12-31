package art.tiary.mfqm.content;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraftforge.gametest.*;
import art.tiary.mfqm.content.LegacyBlocks.Gas;
import static art.tiary.mfqm.content.LegacyFluids.MaterialLiquid.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public class HazardTests {
    static class Rolls extends LegacyRandomSource {
        int calls,bound,hit;
        Rolls(int hit){super(1);this.hit=hit;}
        public int nextInt(int n){bound=n;return ++calls==hit || hit==0?0:n-1;}
    }
    @GameTest(template="pool_test",batch="gas11")
    public static void gas(GameTestHelper h) {
        var l=h.getLevel();
        var p=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(l);
        var old=p.getItemBySlot(EquipmentSlot.HEAD);
        try {
            var mask=new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mfqm","gas_mask")));
            h.assertTrue(mask.getItem() instanceof ArmorItem a && a.getEquipmentSlot()==EquipmentSlot.HEAD && !mask.isDamageableItem(),"mask");
            var helmet=new ItemStack(Items.IRON_HELMET);
            helmet.setHoverName(net.minecraft.network.chat.Component.literal("gas mask"));
            var resp=new ItemStack(Items.IRON_HELMET);
            resp.enchant(Enchantments.RESPIRATION,1);
            for(var gear:new ItemStack[]{ItemStack.EMPTY,helmet,mask,resp}) {
                p.removeAllEffects();
                p.setItemSlot(EquipmentSlot.HEAD,gear);
                Gas.expose(p,5,25,new Rolls(0));
                h.assertTrue(p.hasEffect(MobEffects.WITHER)==(gear==helmet||gear.isEmpty()),"guard "+gear);
                System.out.println("DEV11 gear "+gear+" "+p.getActiveEffects());
            }
            p.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);
            for(int n=0;n<=15;n++) {
                int count=n<3?3:n==3?5:n==4?7:9;
                for(int hit=-1;hit<=count;hit++){
                    var r=new Rolls(hit);
                    p.removeAllEffects();
                    Gas.expose(p,n,n*5+1,r);
                    h.assertTrue(r.calls==0,"off phase");
                    Gas.expose(p,n,n*5,r);
                    h.assertTrue(r.calls==count && r.bound==5 && p.getActiveEffects().isEmpty()==(hit<0),"branch "+n+" "+hit);
                    System.out.println("DEV11 rolls "+n+" "+hit+" "+p.getActiveEffects());
                }
            }
            p.setItemSlot(EquipmentSlot.HEAD,mask);
            Gas.expose(p,5,25,new Rolls(0));
            h.assertTrue(p.hasEffect(MobEffects.WITHER),"cleared prior");
            var cell=h.absolutePos(new BlockPos(4,4,4));
            h.assertTrue(Gas.first(p,l,cell)&&!Gas.first(p,l,cell)&&Gas.first(p,l,cell.above()),"duplicate");
            var pig=EntityType.PIG.create(l);
            pig.setItemSlot(EquipmentSlot.HEAD,mask);
            Gas.expose(pig,0,80,new Rolls(0));
            h.assertTrue(pig.hasEffect(MobEffects.HUNGER),"nonplayer");
        } finally {
            p.removeAllEffects();
            p.setItemSlot(EquipmentSlot.HEAD,old);
        }
        h.succeed();
    }

    @GameTest(template="pool_test",batch="acid11")
    public static void acid(GameTestHelper h) {
        var l=h.getLevel();
        var pig=EntityType.PIG.create(l);
        var r=new Rolls(0);
        for(int level:new int[]{0,2,4,6,8}) {
            int m=acidMeta(level);
            int t=8+m;
            pig.setPos(0,10.25,0);
            h.assertTrue(acidRequest(pig,10,m,t,r)==0,"threshold");
            pig.setPos(0,10.24,0);
            h.assertTrue(acidRequest(pig,10,m,t,r)==1 && r.bound==2+m,"shallow");
            h.assertTrue(acidRequest(pig,10,m,t,new Rolls(-1))==0 && acidRequest(pig,10,m,t+1,r)==0,"miss");
            h.assertTrue(acidRequest(pig,12,m,t,r)==2,"minimum");
        }
        var food=new ItemEntity(l,0,10,0,new ItemStack(Items.APPLE));
        h.assertTrue(acidRequest(food,10,0,8,r)==.1f,"food");
        food.setItem(new ItemStack(Items.STICK));
        h.assertTrue(acidRequest(food,10,0,8,r)==0,"nonfood");
        var cell=h.absolutePos(new BlockPos(4,5,4));
        var acid=LegacyFluids.ALL.get("acid").source().get().getSource(false).createLegacyBlock();
        for(var mob:new LivingEntity[]{pig,EntityType.COW.create(l)}) {
            if(mob!=pig)mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(60);
            mob.setHealth(mob.getMaxHealth());
            mob.setPos(cell.getX()+.5,cell.getY()-1.1,cell.getZ()+.5);
            float before=mob.getHealth();
            float request=acidRequest(mob,cell.getY(),0,1,r);
            acid.entityInside(l,cell,mob);
            acid.entityInside(l,cell,mob);
            System.out.println("DEV11 damage "+before+" "+request+" "+mob.getHealth());
            h.assertTrue(before-mob.getHealth()==(mob==pig?2f:6f),"deep");
        }
        h.succeed();
    }
}
