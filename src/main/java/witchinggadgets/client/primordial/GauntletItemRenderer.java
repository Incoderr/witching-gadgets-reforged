package witchinggadgets.client.primordial;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import thaumcraft.aspect.Aspect;
import thaumcraft.client.platform.TcRenderTypes;
import thaumcraft.client.render.model.ObjModel;
import witchinggadgets.WitchingGadgets;
import witchinggadgets.gems.InfusedGemItem;
import witchinggadgets.primordial.PrimordialGauntletItem;

@EventBusSubscriber(modid = WitchingGadgets.MODID, value = Dist.CLIENT)
public class GauntletItemRenderer implements SpecialModelRenderer<ItemStack> {
    private static final Identifier MODEL = WitchingGadgets.id("obj/gauntlet.obj");
    private static final Identifier BRACELET = WitchingGadgets.id("textures/models/primordialbracelet.png");
    private static final Identifier RUNES = WitchingGadgets.id("textures/gui/bracelet.png");
    private static final Identifier WHITE = WitchingGadgets.id("textures/models/white.png");
    private static final float RUNE_SCALE = 1.004F;
    private static final float FINGER_SCALE = 1.01F;
    private static final float[][] JOINTS = {
        {0.09375F, 0.625F, 0.0833167F},
        {0.09375F, 0.625F, -0.0913815F},
        {0.03125F, 0.625F, -0.0913815F},
        {-0.03125F, 0.625F, -0.0913815F},
        {-0.09375F, 0.625F, -0.0913815F},
    };
    private static final String[] FINGERS = {"Thumb", "Index", "Middle", "Ring", "Pinky"};
    private static final int[][] OVERLAY = {
        {93, 25, 79}, {103, 39, 90}, {113, 52, 100}, {123, 67, 111}, {132, 80, 122}, {141, 94, 132}, {152, 108, 142}, {161, 122, 153},
        {171, 135, 164}, {161, 122, 153}, {152, 108, 142}, {141, 94, 132}, {132, 80, 122}, {123, 67, 111}, {113, 52, 100}, {103, 39, 90},
    };

    private final boolean node;

    private GauntletItemRenderer(boolean node) {
        this.node = node;
    }

    @Override
    public @Nullable ItemStack extractArgument(ItemStack stack) {
        return stack;
    }

    private static void part(SubmitNodeCollector collector, PoseStack poseStack, Identifier texture, String name, int color, int light) {
        ObjModel obj = ObjModel.get(MODEL);
        collector.submitCustomGeometry(poseStack, TcRenderTypes.entityCutoutNoCull(texture), (pose, buffer) -> obj.renderPart(name, pose, buffer, color, light));
    }

    private static void overlay(SubmitNodeCollector collector, PoseStack poseStack, Identifier texture, String name, float scale, int color, int light) {
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        part(collector, poseStack, texture, name, color, light);
        poseStack.popPose();
    }

    private static int rgb(int r, int g, int b) {
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    @Override
    public void submit(@Nullable ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.1F, 0.5F);
        submitGlove(stack, poseStack, collector, lightCoords);
        if (node && stack != null) {
            submitFacingNode(stack, poseStack, collector);
        }
        poseStack.popPose();
    }

    private static void submitFacingNode(ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        Vector3f center = poseStack.last().pose().transformPosition(0.0F, 0.675F, 0.0F, new Vector3f());
        Vector3f size = poseStack.last().pose().getScale(new Vector3f());
        PoseStack facing = new PoseStack();
        facing.translate(center.x(), center.y(), center.z());
        facing.rotate(minecraft.gameRenderer.mainCamera().rotation());
        facing.rotateDegrees(Axis.YP, 180.0F);
        facing.scale(size.x(), size.y(), size.x());
        GauntletHandRenderer.submitNode(stack, facing, collector, minecraft.player.tickCount);
    }

    public static void submitArm(Identifier skin, PoseStack poseStack, SubmitNodeCollector collector, int light) {
        ObjModel obj = ObjModel.get(MODEL);
        collector.submitCustomGeometry(poseStack, TcRenderTypes.entityCutoutNoCull(skin), (pose, buffer) -> obj.renderPart("Arm_00", pose, new LegacySkinUv(buffer), 0xFFFFFFFF, light));
    }

    private record LegacySkinUv(VertexConsumer delegate) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            delegate.setColor(r, g, b, a);
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            delegate.setColor(color);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v * 0.5F);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            delegate.setUv3(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            delegate.setLineWidth(width);
            return this;
        }
    }

    public static void submitGlove(@Nullable ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords) {
        int ticks = Minecraft.getInstance().player == null ? 0 : Minecraft.getInstance().player.tickCount;
        int grey = rgb(204, 204, 204);
        part(collector, poseStack, BRACELET, "Guard_Arm_04", grey, lightCoords);
        part(collector, poseStack, BRACELET, "Guard_Hand_05", grey, lightCoords);
        int[] overlay = OVERLAY[ticks % 32 / 2];
        for (int f = 0; f < FINGERS.length; f++) {
            poseStack.pushPose();
            poseStack.translate(JOINTS[f][0], JOINTS[f][1], JOINTS[f][2]);
            part(collector, poseStack, BRACELET, "Finger_" + FINGERS[f] + "_f" + f, 0xFFFFFFFF, lightCoords);
            overlay(collector, poseStack, BRACELET, "Finger_" + FINGERS[f] + "_Overlay_f" + f + "_1", FINGER_SCALE, rgb(overlay[0], overlay[1], overlay[2]), lightCoords);
            poseStack.popPose();
        }
        float rune = ticks % 32 + 1;
        if (rune > 15) {
            rune = 16 - (rune - 16);
        }
        int runeLevel = Math.max(0, Math.min(255, (int) (rune * 0.2F * 255)));
        overlay(collector, poseStack, RUNES, "Runes_06", RUNE_SCALE, rgb(runeLevel, runeLevel, runeLevel), lightCoords);
        if (stack != null) {
            NonNullList<ItemStack> gems = PrimordialGauntletItem.gems(stack);
            for (int g = 0; g < gems.size(); g++) {
                ItemStack gem = gems.get(g);
                Aspect aspect = InfusedGemItem.aspect(gem);
                if (gem.isEmpty() || aspect == null) {
                    continue;
                }
                int color = aspect.getColor();
                int divisor = gem.isDamaged() ? 2 : 1;
                part(collector, poseStack, WHITE, "Gem0" + g + "_oval0" + g, rgb((color >> 16 & 255) / divisor, (color >> 8 & 255) / divisor, (color & 255) / divisor), lightCoords);
            }
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (float x : new float[] {0.3254F, 0.6338F}) {
            for (float y : new float[] {0.475F, 0.9076F}) {
                for (float z : new float[] {0.3459F, 0.6594F}) {
                    output.accept(new Vector3f(x, y, z));
                }
            }
        }
    }

    @SubscribeEvent
    static void register(RegisterSpecialModelRendererEvent event) {
        event.register(WitchingGadgets.id("primordial_gauntlet"), Unbaked.MAP_CODEC);
    }

    public record Unbaked(boolean node) implements SpecialModelRenderer.Unbaked<ItemStack> {
        public static final MapCodec<Unbaked> MAP_CODEC = Codec.BOOL.optionalFieldOf("node", false).xmap(Unbaked::new, Unbaked::node);

        @Override
        public GauntletItemRenderer bake(BakingContext context) {
            return new GauntletItemRenderer(node);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
