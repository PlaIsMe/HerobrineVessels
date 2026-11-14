package com.pla.herobrine_vessels.client.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import java.util.List;
import java.util.Map;
import static com.pla.herobrine_vessels.client.model.VesselModelParts.cube;
import static com.pla.herobrine_vessels.client.model.VesselModelParts.part;

/** Java export of bstylia14's credited Blockbench asset; see NOTICE.md (AFL-3.0). */
public final class VesselColossusModel {
    private VesselColossusModel() {}
    public static ModelPart createRoot() {
        return part(0, 0, 0, 0, 0, 0, List.of(), Map.ofEntries(Map.entry("bone", bone0())));
    }

    public static Vector3f impactFoot(VesselAnimationModel model) {
        return model.samplePoint(1, new String[]{"bone", "LeftLeg", "left_lower"}, new Vector3f(0F, -7.6F, 0F));
    }

    private static ModelPart bone0() {
        return part(0F, 3.1F, 0F, 0F, 0F, 0F,
                List.of(),
                Map.ofEntries(Map.entry("Body", bone1()), Map.entry("LeftLeg", bone13()), Map.entry("RightLeg", bone17())));
    }

    private static ModelPart bone1() {
        return part(0F, 11.4F, 0F, 0F, 0F, 0F,
                List.of(cube(-4.8F, -0.1F, -2.4F, 9.6F, 14.4F, 4.8F, 0F, 128F, 128F, new float[][]{{4F, 36F, 8F, 12F}, {16F, 36F, 8F, 12F}, {12F, 36F, 4F, 12F}, {0F, 36F, 4F, 12F}, {4F, 32F, 8F, 4F}, {12F, 36F, 8F, -4F}})),
                Map.ofEntries(Map.entry("dark6", bone2()), Map.entry("RightArm", bone3()), Map.entry("LeftArm", bone7()), Map.entry("Head", bone11())));
    }

    private static ModelPart bone2() {
        return part(0F, 7.1F, 0F, 0F, 0F, 0F,
                List.of(cube(-4.85F, -7.25F, -2.45F, 9.7F, 14.5F, 4.9F, 1.25F, 128F, 128F, new float[][]{{32F, 32F, 8F, 12F}, {44F, 32F, 8F, 12F}, {40F, 32F, 4F, 12F}, {28F, 32F, 4F, 12F}, {32F, 28F, 8F, 4F}, {40F, 32F, 8F, -4F}})),
                Map.ofEntries());
    }

    private static ModelPart bone3() {
        return part(-5F, 13F, 0F, 0F, 0F, 0F,
                List.of(cube(-4.6F, -5.9F, -2.4F, 4.8F, 7.2F, 4.8F, 0F, 128F, 128F, new float[][]{{60F, 16F, 4F, 6F}, {68F, 16F, 4F, 6F}, {64F, 16F, 4F, 6F}, {56F, 16F, 4F, 6F}, {60F, 12F, 4F, 4F}, {64F, 16F, 4F, -4F}})),
                Map.ofEntries(Map.entry("dark4", bone4()), Map.entry("right_fore", bone5())));
    }

    private static ModelPart bone4() {
        return part(-2.2F, -2.3F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.45F, -3.65F, -2.45F, 4.9F, 7.3F, 4.9F, 1.25F, 128F, 128F, new float[][]{{4F, 52F, 4F, 6F}, {12F, 52F, 4F, 6F}, {8F, 52F, 4F, 6F}, {0F, 52F, 4F, 6F}, {4F, 48F, 4F, 4F}, {8F, 52F, 4F, -4F}})),
                Map.ofEntries());
    }

    private static ModelPart bone5() {
        return part(-2.2F, -6.5F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.4F, -6.6F, -2.4F, 4.8F, 7.2F, 4.8F, 0F, 128F, 128F, new float[][]{{24F, 48F, 4F, 6F}, {32F, 48F, 4F, 6F}, {28F, 48F, 4F, 6F}, {20F, 48F, 4F, 6F}, {24F, 44F, 4F, 4F}, {28F, 48F, 4F, -4F}})),
                Map.ofEntries(Map.entry("dark5", bone6())));
    }

    private static ModelPart bone6() {
        return part(0F, -3.6F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.45F, -3.65F, -2.45F, 4.9F, 7.3F, 4.9F, 1.25F, 128F, 128F, new float[][]{{60F, 4F, 4F, 6F}, {68F, 4F, 4F, 6F}, {64F, 4F, 4F, 6F}, {56F, 4F, 4F, 6F}, {60F, 0F, 4F, 4F}, {64F, 4F, 4F, -4F}})),
                Map.ofEntries());
    }

    private static ModelPart bone7() {
        return part(5F, 12F, 0F, 0F, 0F, 0F,
                List.of(cube(-0.2F, -4.9F, -2.4F, 4.8F, 7.2F, 4.8F, 0F, 128F, 128F, new float[][]{{40F, 48F, 4F, 6F}, {48F, 48F, 4F, 6F}, {44F, 48F, 4F, 6F}, {36F, 48F, 4F, 6F}, {40F, 44F, 4F, 4F}, {44F, 48F, 4F, -4F}})),
                Map.ofEntries(Map.entry("dark2", bone8()), Map.entry("left_fore", bone9())));
    }

    private static ModelPart bone8() {
        return part(2.2F, -1.3F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.45F, -3.65F, -2.45F, 4.9F, 7.3F, 4.9F, 1.25F, 128F, 128F, new float[][]{{16F, 58F, 4F, 6F}, {24F, 58F, 4F, 6F}, {20F, 58F, 4F, 6F}, {12F, 58F, 4F, 6F}, {16F, 54F, 4F, 4F}, {20F, 58F, 4F, -4F}})),
                Map.ofEntries());
    }

    private static ModelPart bone9() {
        return part(2.2F, -5.5F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.4F, -6.6F, -2.4F, 4.8F, 7.2F, 4.8F, 0F, 128F, 128F, new float[][]{{32F, 58F, 4F, 6F}, {40F, 58F, 4F, 6F}, {36F, 58F, 4F, 6F}, {28F, 58F, 4F, 6F}, {32F, 54F, 4F, 4F}, {36F, 58F, 4F, -4F}})),
                Map.ofEntries(Map.entry("dark3", bone10())));
    }

    private static ModelPart bone10() {
        return part(0F, -3.6F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.45F, -3.65F, -2.45F, 4.9F, 7.3F, 4.9F, 1.25F, 128F, 128F, new float[][]{{52F, 54F, 4F, 6F}, {60F, 54F, 4F, 6F}, {56F, 54F, 4F, 6F}, {48F, 54F, 4F, 6F}, {52F, 50F, 4F, 4F}, {56F, 54F, 4F, -4F}})),
                Map.ofEntries());
    }

    private static ModelPart bone11() {
        return part(0F, 17.4F, 0F, 0F, 0F, 0F,
                List.of(cube(-4.8F, -3.1F, -4.8F, 9.6F, 9.6F, 9.6F, 0F, 128F, 128F, new float[][]{{8F, 24F, 8F, 8F}, {24F, 24F, 8F, 8F}, {16F, 24F, 8F, 8F}, {0F, 24F, 8F, 8F}, {8F, 16F, 8F, 8F}, {16F, 24F, 8F, -8F}})),
                Map.ofEntries(Map.entry("dark1", bone12())));
    }

    private static ModelPart bone12() {
        return part(0F, 1.3F, -3.06667F, 0F, 0F, 0F,
                List.of(cube(-4.9F, -4.5F, -1.83333F, 9.8F, 9.8F, 9.8F, 1.5F, 128F, 128F, new float[][]{{8F, 8F, 8F, 8F}, {24F, 8F, 8F, 8F}, {16F, 8F, 8F, 8F}, {0F, 8F, 8F, 8F}, {8F, 0F, 8F, 8F}, {16F, 8F, 8F, -8F}})),
                Map.ofEntries());
    }

    private static ModelPart bone13() {
        return part(2.28F, 14.4F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.4F, -10.3F, -2.4F, 4.8F, 7.2F, 4.8F, 0F, 128F, 128F, new float[][]{{56F, 28F, 4F, 6F}, {64F, 28F, 4F, 6F}, {60F, 28F, 4F, 6F}, {52F, 28F, 4F, 6F}, {56F, 24F, 4F, 4F}, {60F, 28F, 4F, -4F}})),
                Map.ofEntries(Map.entry("left_lower", bone14()), Map.entry("dark7", bone16())));
    }

    private static ModelPart bone14() {
        return part(0F, -9.9F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.4F, -7.6F, -2.4F, 4.8F, 7.2F, 4.8F, 0F, 128F, 128F, new float[][]{{48F, 10F, 4F, 6F}, {56F, 10F, 4F, 6F}, {52F, 10F, 4F, 6F}, {44F, 10F, 4F, 6F}, {48F, 6F, 4F, 4F}, {52F, 10F, 4F, -4F}})),
                Map.ofEntries(Map.entry("dark9", bone15())));
    }

    private static ModelPart bone15() {
        return part(0F, -4F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.45F, -3.65F, -2.45F, 4.9F, 7.3F, 4.9F, 1.25F, 128F, 128F, new float[][]{{32F, 16F, 4F, 6F}, {40F, 16F, 4F, 6F}, {36F, 16F, 4F, 6F}, {28F, 16F, 4F, 6F}, {32F, 12F, 4F, 4F}, {36F, 16F, 4F, -4F}})),
                Map.ofEntries());
    }

    private static ModelPart bone16() {
        return part(0F, -6.1F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.45F, -3.65F, -2.45F, 4.9F, 7.3F, 4.9F, 1.25F, 128F, 128F, new float[][]{{80F, 20F, 4F, 6F}, {88F, 20F, 4F, 6F}, {84F, 20F, 4F, 6F}, {76F, 20F, 4F, 6F}, {80F, 16F, 4F, 4F}, {84F, 20F, 4F, -4F}})),
                Map.ofEntries());
    }

    private static ModelPart bone17() {
        return part(-2.28F, 14.4F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.4F, -10.3F, -2.4F, 4.8F, 7.2F, 4.8F, 0F, 128F, 128F, new float[][]{{56F, 38F, 4F, 6F}, {64F, 38F, 4F, 6F}, {60F, 38F, 4F, 6F}, {52F, 38F, 4F, 6F}, {56F, 34F, 4F, 4F}, {60F, 38F, 4F, -4F}})),
                Map.ofEntries(Map.entry("right_lower", bone18()), Map.entry("dark8", bone20())));
    }

    private static ModelPart bone18() {
        return part(0F, -9.9F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.4F, -7.6F, -2.4F, 4.8F, 7.2F, 4.8F, 0F, 128F, 128F, new float[][]{{44F, 22F, 4F, 6F}, {52F, 22F, 4F, 6F}, {48F, 22F, 4F, 6F}, {40F, 22F, 4F, 6F}, {44F, 18F, 4F, 4F}, {48F, 22F, 4F, -4F}})),
                Map.ofEntries(Map.entry("dark10", bone19())));
    }

    private static ModelPart bone19() {
        return part(0F, -4F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.45F, -3.65F, -2.45F, 4.9F, 7.3F, 4.9F, 1.25F, 128F, 128F, new float[][]{{36F, 4F, 4F, 6F}, {44F, 4F, 4F, 6F}, {40F, 4F, 4F, 6F}, {32F, 4F, 4F, 6F}, {36F, 0F, 4F, 4F}, {40F, 4F, 4F, -4F}})),
                Map.ofEntries());
    }

    private static ModelPart bone20() {
        return part(0F, -6.1F, 0F, 0F, 0F, 0F,
                List.of(cube(-2.45F, -3.65F, -2.45F, 4.9F, 7.3F, 4.9F, 1.25F, 128F, 128F, new float[][]{{78F, 4F, 4F, 6F}, {86F, 4F, 4F, 6F}, {82F, 4F, 4F, 6F}, {74F, 4F, 4F, 6F}, {78F, 0F, 4F, 4F}, {82F, 4F, 4F, -4F}})),
                Map.ofEntries());
    }

    public static final AnimationDefinition ANIMATION = AnimationDefinition.Builder.withLength(4F)
            .addAnimation("bone", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 180F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(2.5F, 160F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1F, KeyframeAnimations.degreeVec(-22.27023F, 172.2F, 0.83053F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("bone", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, -44F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75F, KeyframeAnimations.posVec(0F, -44F, -13F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1F, KeyframeAnimations.posVec(0F, -44F, -4F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("bone", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(15F, 15F, 15F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("Body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-17.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(-17.64168F, 7.15102F, -2.26708F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.2083F, KeyframeAnimations.degreeVec(-19.99579F, 2.45321F, -0.54877F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("RightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(23.65859F, 4.76201F, 20.96549F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(24.04789F, 1.7254F, 27.83508F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.9167F, KeyframeAnimations.degreeVec(53.44977F, 9.797F, 21.89669F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -17.5F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("LeftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(18.16791F, 0.63882F, -18.16791F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(17.94318F, 2.96637F, -25.30163F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1F, KeyframeAnimations.degreeVec(-8.90719F, 4.57861F, -15.40839F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 15F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("Head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-17.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(-18.07779F, 14.2906F, -4.60659F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("LeftLeg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(37.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(106.8531F, 14.0761F, -5.23619F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.9167F, KeyframeAnimations.degreeVec(45.84373F, 16.10374F, 7.51729F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(-95F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("RightLeg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, 17.5F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .build();
}
