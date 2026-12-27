package witchinggadgets.client.primordial;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Vector3f;
import thaumcraft.aspect.Aspect;
import thaumcraft.client.platform.TcRenderTypes;
import thaumcraft.client.render.model.ObjModel;
import witchinggadgets.WitchingGadgets;
import witchinggadgets.gems.InfusedGemItem;
import witchinggadgets.primordial.PrimordialFeature;
import witchinggadgets.primordial.PrimordialGauntletItem;

@EventBusSubscriber(modid = WitchingGadgets.MODID, value = Dist.CLIENT)
public class GauntletItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation MODEL = WitchingGadgets.id("obj/gauntlet.obj");
    private static final ResourceLocation BRACELET = WitchingGadgets.id("textures/models/primordialbracelet.png");
    private static final ResourceLocation RUNES = WitchingGadgets.id("textures/gui/bracelet.png");
    private static final ResourceLocation WHITE = WitchingGadgets.id("textures/models/white.png");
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
    private static GauntletItemRenderer instance;

    public GauntletItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static void part(MultiBufferSource buffers, PoseStack poseStack, ResourceLocation texture, String name, int color, int light) {
        ObjModel.get(MODEL).renderPart(name, poseStack.last(), buffers.getBuffer(TcRenderTypes.entityCutoutNoCull(texture)), color, light);
    }

    private static void overlay(MultiBufferSource buffers, PoseStack poseStack, ResourceLocation texture, String name, float scale, int color, int light) {
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        part(buffers, poseStack, texture, name, color, light);
        poseStack.popPose();
    }

    private static int rgb(int r, int g, int b) {
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.1F, 0.5F);
        renderGlove(stack, poseStack, buffers, light);
        if (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.GROUND) {
            renderFacingNode(stack, poseStack, buffers);
        }
        poseStack.popPose();
    }

    private static void renderFacingNode(ItemStack stack, PoseStack poseStack, MultiBufferSource buffers) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        Vector3f center = poseStack.last().pose().transformPosition(0.0F, 0.675F, 0.0F, new Vector3f());
        Vector3f size = poseStack.last().pose().getScale(new Vector3f());
        PoseStack facing = new PoseStack();
        facing.translate(center.x(), center.y(), center.z());
        facing.mulPose(minecraft.gameRenderer.getMainCamera().rotation());
        facing.mulPose(Axis.YP.rotationDegrees(180.0F));
        facing.scale(size.x(), size.y(), size.x());
        GauntletHandRenderer.submitNode(stack, facing, buffers, minecraft.player.tickCount);
    }

    public static void renderArm(ResourceLocation skin, PoseStack poseStack, MultiBufferSource buffers, int light) {
        ObjModel.get(MODEL).renderPart("Arm_00", poseStack.last(), new LegacySkinUv(buffers.getBuffer(TcRenderTypes.entityCutoutNoCull(skin))), 0xFFFFFFFF, light);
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
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }
    }

    public static void renderGlove(ItemStack stack, PoseStack poseStack, MultiBufferSource buffers, int light) {
        int ticks = Minecraft.getInstance().player == null ? 0 : Minecraft.getInstance().player.tickCount;
        int grey = rgb(204, 204, 204);
        part(buffers, poseStack, BRACELET, "Guard_Arm_04", grey, light);
        part(buffers, poseStack, BRACELET, "Guard_Hand_05", grey, light);
        int[] tint = OVERLAY[ticks % 32 / 2];
        for (int f = 0; f < FINGERS.length; f++) {
            poseStack.pushPose();
            poseStack.translate(JOINTS[f][0], JOINTS[f][1], JOINTS[f][2]);
            part(buffers, poseStack, BRACELET, "Finger_" + FINGERS[f] + "_f" + f, 0xFFFFFFFF, light);
            overlay(buffers, poseStack, BRACELET, "Finger_" + FINGERS[f] + "_Overlay_f" + f + "_1", FINGER_SCALE, rgb(tint[0], tint[1], tint[2]), light);
            poseStack.popPose();
        }
        float rune = ticks % 32 + 1;
        if (rune > 15) {
            rune = 16 - (rune - 16);
        }
        int runeLevel = Math.max(0, Math.min(255, (int) (rune * 0.2F * 255)));
        overlay(buffers, poseStack, RUNES, "Runes_06", RUNE_SCALE, rgb(runeLevel, runeLevel, runeLevel), light);
        NonNullList<ItemStack> gems = PrimordialGauntletItem.gems(stack);
        for (int g = 0; g < gems.size(); g++) {
            ItemStack gem = gems.get(g);
            Aspect aspect = InfusedGemItem.aspect(gem);
            if (gem.isEmpty() || aspect == null) {
                continue;
            }
            int color = aspect.getColor();
            int divisor = gem.isDamaged() ? 2 : 1;
            part(buffers, poseStack, WHITE, "Gem0" + g + "_oval0" + g, rgb((color >> 16 & 255) / divisor, (color >> 8 & 255) / divisor, (color & 255) / divisor), light);
        }
    }

    @SubscribeEvent
    static void registerExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (instance == null) {
                    instance = new GauntletItemRenderer();
                }
                return instance;
            }
        }, PrimordialFeature.PRIMORDIAL_GAUNTLET.get());
    }
}
