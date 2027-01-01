package com.coolerpromc.experienceskills.platform;

import com.coolerpromc.experienceskills.Constants;
import com.coolerpromc.experienceskills.platform.services.IRegistryHelper;
import com.coolerpromc.experienceskills.platform.util.CreativeTabOutput;
import com.coolerpromc.experienceskills.platform.util.RegistryHandler;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class FabricRegistryHelper implements IRegistryHelper {
    public static final List<RegistryHandler<Attribute, Attribute>> ATTRIBUTES = new ArrayList<>();

    @Override
    public <T extends Block> RegistryHandler.Blocks<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> func, BlockBehaviour.Properties p) {
        ResourceKey<Block> key = IRegistryHelper.blockKey(name);
        Holder<Block> holder = Registry.registerForHolder(BuiltInRegistries.BLOCK, key, func.apply(p));

        return () -> holder;
    }

    @Override
    public <T extends Item> RegistryHandler.Items<T> registerItem(String name, Function<Item.Properties, T> func, Item.Properties p) {
        ResourceKey<Item> key = IRegistryHelper.itemKey(name);
        Holder<Item> holder = Registry.registerForHolder(BuiltInRegistries.ITEM, key, func.apply(p));

        return () -> holder;
    }

    @Override
    public <T extends Entity> RegistryHandler.Entities<T> registerEntity(String name, EntityType.EntityFactory<T> factory, MobCategory category, UnaryOperator<EntityType.Builder<T>> builder) {
        ResourceKey<EntityType<?>> key = IRegistryHelper.entityKey(name);
        // Fabric skips vanilla data fixer lookup for mod entities when the schema name is null.
        Holder<EntityType<?>> holder = Registry.registerForHolder(BuiltInRegistries.ENTITY_TYPE, key, builder.apply(EntityType.Builder.of(factory, category)).build(null));

        return () -> holder;
    }

    @Override
    public RegistryHandler<CreativeModeTab, CreativeModeTab> registerCreativeTab(String name, Supplier<ItemStack> icon, Component title, BiConsumer<CreativeTabOutput, CreativeModeTab.ItemDisplayParameters> entries) {
        Holder<CreativeModeTab> holder = Registry.registerForHolder(BuiltInRegistries.CREATIVE_MODE_TAB, Constants.id(name), FabricItemGroup.builder().icon(icon).title(title).displayItems((p, o) -> entries.accept(o::accept, p)).build());
        return () -> holder;
    }

    @Override
    public <T> RegistryHandler.Components<T> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        Holder<DataComponentType<?>> holder = Registry.registerForHolder(BuiltInRegistries.DATA_COMPONENT_TYPE, Constants.id(name), builder.apply(new DataComponentType.Builder<>()).build());
        return () -> holder;
    }

    @Override
    public <T> RegistryHandler<EntityDataSerializer<?>, EntityDataSerializer<T>> registerEntityDataSerializer(String name, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        EntityDataSerializer<T> serializer = EntityDataSerializer.forValueType(streamCodec);
        EntityDataSerializers.registerSerializer(serializer);

        return new RegistryHandler<>() {
            @Override
            public Holder<EntityDataSerializer<?>> holder() {
                return Holder.direct(serializer);
            }

            @Override
            public EntityDataSerializer<T> get() {
                return serializer;
            }
        };
    }

    @Override
    public <A extends ArgumentType<?>> RegistryHandler<ArgumentTypeInfo<?, ?>, SingletonArgumentInfo<A>> registerArgumentType(String name, Class<A> argumentClass, SingletonArgumentInfo<A> type) {
        ResourceLocation id = Constants.id(name);
        net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry.registerArgumentType(id, argumentClass, type);
        var holder = BuiltInRegistries.COMMAND_ARGUMENT_TYPE.wrapAsHolder(type);

        return () -> holder;
    }

    @Override
    public RegistryHandler<ResourceLocation, ResourceLocation> registerStat(String namespace, String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, name);
        Holder<ResourceLocation> holder = Registry.registerForHolder(BuiltInRegistries.CUSTOM_STAT, id, id);
        return () -> holder;
    }

    @Override
    public RegistryHandler<Attribute, Attribute> registerAttribute(String namespace, String name, Attribute attribute) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, name);
        Holder<Attribute> holder = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, id, attribute);
        RegistryHandler<Attribute, Attribute> registryHandler = () -> holder;
        ATTRIBUTES.add(registryHandler);
        return registryHandler;
    }

    @Override
    public List<RegistryHandler<Attribute, Attribute>> getRegisteredAttributes() {
        return ATTRIBUTES;
    }

    @Override
    public RegistryHandler<MobEffect, MobEffect> registerMobEffect(String name, Supplier<MobEffect> effect) {
        Holder<MobEffect> holder = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Constants.id(name), effect.get());
        return () -> holder;
    }

    @Override
    public RegistryHandler<Potion, Potion> registerPotion(String name, Supplier<Potion> potion) {
        Holder<Potion> holder = Registry.registerForHolder(BuiltInRegistries.POTION, Constants.id(name), potion.get());
        return () -> holder;
    }
}
