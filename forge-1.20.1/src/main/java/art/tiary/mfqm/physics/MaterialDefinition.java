package art.tiary.mfqm.physics;

import java.util.function.ToDoubleFunction;

/** Immutable contact response. The legacy profile is retained for saves, HUD and compatibility packets. */
public record MaterialDefinition(String id, MaterialProfile legacy, double retention, double buoyancy,
        int maxStuck, int priority, double movementPenalty, double fallDivisor, double groundedRetention,
        boolean centerDeep, double depthOffset, ToDoubleFunction<MotionMath.Policy> baseSpeed) {
    public static MaterialDefinition inherited(String id, MaterialProfile profile) {
        boolean mud = profile == MaterialProfile.MUD;
        return new MaterialDefinition(id, profile, profile.horizontalRetention, profile.buoyancy,
                profile.maxStuck, profile.priority, mud ? 5 : 2, mud ? 10 : 2, mud ? .1 : 1,
                profile == MaterialProfile.SOFT_QUICKSAND, 0, switch (profile) {
                    case MUD -> MotionMath.Policy::mudBase;
                    case QUICKSAND -> MotionMath.Policy::quicksandBase;
                    case SOFT_QUICKSAND -> MotionMath.Policy::softBase;
                });
    }

    public MaterialDefinition withSurfaceResponse(String stateId, double value, boolean center, double depthOffset) {
        return new MaterialDefinition(stateId, legacy, value, buoyancy, maxStuck, priority,
                movementPenalty, fallDivisor, groundedRetention, center, depthOffset, baseSpeed);
    }
}
