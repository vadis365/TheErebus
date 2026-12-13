package erebus.client.render.entity.renderer.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CentipedeRenderState extends LivingEntityRenderState {
    public int skin;
    public PartState[] bodyParts;
    public PartState tail;

    public static class PartState {
        public double x, y, z;
        public float yaw;
        public float walkPosition;
        public float walkSpeed;
        public int frame;
        public boolean isPartA;
        public boolean tail;
    }
}
