package org.kill.wpr.client.entities.renderer;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.kill.wpr.client.entities.models.UnraveledEntityModel;
import org.kill.wpr.entities.UnraveledEntity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import software.bernie.geckolib.renderer.layer.ItemArmorGeoLayer;

public class UnraveledEntityRenderer extends GeoEntityRenderer<UnraveledEntity> {
    public UnraveledEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new UnraveledEntityModel());
        addRenderLayer(new BlockAndItemGeoLayer<>(this,
                (bone, entity) -> bone.getName().equals("sword")
                        ? entity.getMainHandStack() : null,
                (bone, entity) -> null) {
            @Override
            protected ModelTransformationMode getTransformTypeForStack(GeoBone bone, ItemStack stack, UnraveledEntity entity) {
                return ModelTransformationMode.THIRD_PERSON_RIGHT_HAND;
            }
        });

        addRenderLayer(new ItemArmorGeoLayer<>(this) {
            @Nullable
            @Override
            protected ItemStack getArmorItemForBone(GeoBone bone, UnraveledEntity animatable) {
                return switch (bone.getName()) {
                    case "armorHead" -> this.helmetStack;
                    case "armorBody", "Right Arm Armor", "Left Arm Armor" -> this.chestplateStack;
                    case "Left Leg Armor", "Right Leg Armor" -> this.leggingsStack;
                    default -> null;
                };
            }

            @Override
            protected @NotNull EquipmentSlot getEquipmentSlotForBone(GeoBone bone, ItemStack stack, UnraveledEntity animatable) {
                return switch (bone.getName()) {
                    case "armorHead" -> EquipmentSlot.HEAD;
                    case "armorBody", "Right Arm Armor", "Left Arm Armor" -> EquipmentSlot.CHEST;
                    case "Left Leg Armor", "Right Leg Armor" -> EquipmentSlot.LEGS;
                    default -> super.getEquipmentSlotForBone(bone, stack, animatable);
                };
            }

            @Override
            protected @NotNull ModelPart getModelPartForBone(GeoBone bone, EquipmentSlot slot, ItemStack stack,
                                                             UnraveledEntity animatable, BipedEntityModel<?> baseModel) {
                return switch (bone.getName()) {
                    case "armorHead" -> baseModel.head;
                    case "armorBody" -> baseModel.body;
                    case "Right Arm Armor" -> baseModel.rightArm;
                    case "Left Arm Armor" -> baseModel.leftArm;
                    case "Left Leg Armor" -> baseModel.leftLeg;
                    case "Right Leg Armor" -> baseModel.rightLeg;
                    default -> super.getModelPartForBone(bone, slot, stack, animatable, baseModel);
                };
            }
        });

    }
}
