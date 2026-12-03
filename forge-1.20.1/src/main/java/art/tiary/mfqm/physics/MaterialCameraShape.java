package art.tiary.mfqm.physics;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;

/** Legacy camera rays intersected the faces of a box, including its exit face when the eye was inside. */
public final class MaterialCameraShape {
    // Callers supply single, local material boxes with a finite set of state-dependent bounds.
    private static final ConcurrentHashMap<AABB,VoxelShape> FACES = new ConcurrentHashMap<>();

    public static VoxelShape faces(VoxelShape outline) {
        if (outline.isEmpty()) return outline;
        return FACES.computeIfAbsent(outline.bounds(), box -> Shapes.join(Shapes.create(box),
                Shapes.create(box.deflate(.00001)), BooleanOp.ONLY_FIRST));
    }
    private MaterialCameraShape() {}
}
