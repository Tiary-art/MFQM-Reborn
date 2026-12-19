package art.tiary.mfqm.content;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persistent outcomes keyed by dimension and position; vanilla chunk ticks wake only loaded cells. */
final class MoorRuptures extends SavedData {
    enum Step { COOLDOWN, BREAK, FINISH }
    record Pending(int variant, Step step, long due, BlockPos origin) {}
    private final Map<BlockPos, Pending> jobs = new HashMap<>();

    static MoorRuptures get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(MoorRuptures::load, MoorRuptures::new, "mfqm_moor_ruptures");
    }
    Pending at(BlockPos pos) { return jobs.get(pos); }
    void remove(BlockPos pos) { if (jobs.remove(pos) != null) setDirty(); }
    void schedule(ServerLevel level, BlockPos pos, int variant, Step step, int delay, BlockPos origin) {
        jobs.put(pos.immutable(), new Pending(variant, step, level.getGameTime() + delay, origin.immutable()));
        setDirty();
        level.scheduleTick(pos, level.getBlockState(pos).getBlock(), delay);
    }

    static Step outcome(int draw) {
        if (draw < 30) return Step.COOLDOWN;
        return draw < 80 ? Step.BREAK : Step.FINISH;
    }

    @Override public CompoundTag save(CompoundTag root) {
        var list = new ListTag();
        jobs.forEach((pos, job) -> {
            var tag = new CompoundTag();
            tag.putLong("pos", pos.asLong());
            tag.putLong("origin", job.origin().asLong());
            tag.putLong("due", job.due());
            tag.putInt("variant", job.variant());
            tag.putString("step", job.step().name());
            list.add(tag);
        });
        root.put("pending", list);
        return root;
    }
    static MoorRuptures load(CompoundTag root) {
        var data = new MoorRuptures();
        var list = root.getList("pending", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            var tag = list.getCompound(i);
            for (var step : Step.values()) if (step.name().equals(tag.getString("step"))) {
                data.jobs.put(BlockPos.of(tag.getLong("pos")), new Pending(tag.getInt("variant"), step,
                        tag.getLong("due"), BlockPos.of(tag.getLong("origin"))));
                break;
            }
        }
        return data;
    }
}
