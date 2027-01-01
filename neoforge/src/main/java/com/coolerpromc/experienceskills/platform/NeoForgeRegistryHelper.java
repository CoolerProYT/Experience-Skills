package com.coolerpromc.experienceskills.platform;

import com.coolerpromc.experienceskills.Constants;
import com.coolerpromc.experienceskills.platform.services.IRegistryHelper;
import com.coolerpromc.experienceskills.platform.util.CreativeTabOutput;
import com.coolerpromc.experienceskills.platform.util.RegistryHandler;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceLocation;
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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class NeoForgeRegistryHelper implements IRegistryHelper {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Constants.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, Constants.MODID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Constants.MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, Constants.MODID);
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.MODID);
    public static final DeferredRegister<EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS = DeferredRegister.create(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS, Constants.MODID);
    public static final DeferredRegister<ArgumentTypeInfo<?, ?>> ARGUMENT_TYPE_INFOS = DeferredRegister.create(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, Constants.MODID);
    public static final DeferredRegister<ResourceLocation> STATS = DeferredRegister.create(BuiltInRegistries.CUSTOM_STAT, Constants.MODID);
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, Constants.MODID);
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, Constants.MODID);
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(BuiltInRegistries.POTION, Constants.MODID);
    private static final List<DeferredRegister<?>> DEFERRED_REGISTERS = new ArrayList<>();

    public static final List<RegistryHandler<Attribute, Attribute>> REGISTERED_ATTRIBUTES = new ArrayList<>();

    @Override
    public <T extends Block> RegistryHandler.Blocks<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> func, BlockBehaviour.Properties p) {
        DeferredBlock<T> deferredBlock = BLOCKS.registerBlock(name, func, p);
        return () -> deferredBlock;
    }

    @Override
    public <T extends Item> RegistryHandler.Items<T> registerItem(String name, Function<Item.Properties, T> func, Item.Properties p) {
        DeferredItem<T> deferredItem = ITEMS.registerItem(name, func, p);
        return () -> deferredItem;
    }

    @Override
    public <T extends Entity> RegistryHandler.Entities<T> registerEntity(String name, EntityType.EntityFactory<T> factory, MobCategory category, UnaryOperator<EntityType.Builder<T>> builder) {
        DeferredHolder<EntityType<?>, EntityType<T>> deferredHolder = ENTITIES.register(name, () -> builder.apply(EntityType.Builder.of(factory, category)).build(Constants.id(name).toString()));
        return () -> deferredHolder;
    }

    @Override
    public RegistryHandler<CreativeModeTab, CreativeModeTab> registerCreativeTab(String name, Supplier<ItemStack> icon, Component title, BiConsumer<CreativeTabOutput, CreativeModeTab.ItemDisplayParameters> entries) {
        DeferredHolder<CreativeModeTab, CreativeModeTab> deferredHolder = CREATIVE_TABS.register(name, () -> CreativeModeTab.builder().icon(icon).title(title).displayItems((p, o) -> entries.accept(o::accept, p)).build());
        return () -> deferredHolder;
    }

    @Override
    public <T> RegistryHandler.Components<T> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        DeferredHolder<DataComponentType<?>, DataComponentType<T>> deferredHolder = DATA_COMPONENTS.registerComponentType(name, builder);
        return () -> deferredHolder;
    }

    @Override
    public <T> RegistryHandler<EntityDataSerializer<?>, EntityDataSerializer<T>> registerEntityDataSerializer(String name, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<T>> deferredHolder = ENTITY_DATA_SERIALIZERS.register(name, () -> EntityDataSerializer.forValueType(streamCodec));
        return () -> deferredHolder;
    }

    @Override
    public <A extends ArgumentType<?>> RegistryHandler<ArgumentTypeInfo<?, ?>, SingletonArgumentInfo<A>> registerArgumentType(String name, Class<A> argumentClass, SingletonArgumentInfo<A> type) {
        DeferredHolder<ArgumentTypeInfo<?, ?>, SingletonArgumentInfo<A>> deferredHolder = ARGUMENT_TYPE_INFOS.register(name, () -> net.minecraft.commands.synchronization.ArgumentTypeInfos.registerByClass(argumentClass, type));
        return () -> deferredHolder;
    }

    @Override
    public RegistryHandler<ResourceLocation, ResourceLocation> registerStat(String namespace, String name) {
        DeferredRegister<ResourceLocation> deferredRegister = DeferredRegister.create(BuiltInRegistries.CUSTOM_STAT, namespace);
        DeferredHolder<ResourceLocation, ResourceLocation> deferredHolder = deferredRegister.register(name, () -> ResourceLocation.fromNamespaceAndPath(namespace, name));
        DEFERRED_REGISTERS.add(deferredRegister);
        return () -> deferredHolder;
    }

    @Override
    public RegistryHandler<ResourceLocation, ResourceLocation> registerStat(String name) {
        DeferredHolder<ResourceLocation, ResourceLocation> deferredHolder = STATS.register(name, () -> Constants.id(name));
        return () -> deferredHolder;
    }

    @Override
    public RegistryHandler<Attribute, Attribute> registerAttribute(String namespace, String name, Attribute attribute) {
        DeferredRegister<Attribute> deferredRegister = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, namespace);
        DeferredHolder<Attribute, Attribute> deferredHolder = deferredRegister.register(name, () -> attribute);
        DEFERRED_REGISTERS.add(deferredRegister);
        RegistryHandler<Attribute, Attribute> registryHandler = () -> deferredHolder;
        REGISTERED_ATTRIBUTES.add(registryHandler);
        return registryHandler;
    }

    @Override
    public List<RegistryHandler<Attribute, Attribute>> getRegisteredAttributes() {
        return REGISTERED_ATTRIBUTES;
    }

    @Override
    public RegistryHandler<Attribute, Attribute> registerAttribute(String name, Attribute attribute) {
        DeferredHolder<Attribute, Attribute> deferredHolder = ATTRIBUTES.register(name, () -> attribute);
        RegistryHandler<Attribute, Attribute> registryHandler = () -> deferredHolder;
        REGISTERED_ATTRIBUTES.add(registryHandler);
        return registryHandler;
    }

    @Override
    public RegistryHandler<MobEffect, MobEffect> registerMobEffect(String name, Supplier<MobEffect> effect) {
        DeferredHolder<MobEffect, MobEffect> deferredHolder = MOB_EFFECTS.register(name, effect);
        return () -> deferredHolder;
    }

    @Override
    public RegistryHandler<Potion, Potion> registerPotion(String name, Supplier<Potion> potion) {
        DeferredHolder<Potion, Potion> deferredHolder = POTIONS.register(name, potion);
        return () -> deferredHolder;
    }

    public static void register(IEventBus eventBus){
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
        CREATIVE_TABS.register(eventBus);
        DATA_COMPONENTS.register(eventBus);
        ENTITIES.register(eventBus);
        ATTACHMENTS.register(eventBus);
        ENTITY_DATA_SERIALIZERS.register(eventBus);
        ARGUMENT_TYPE_INFOS.register(eventBus);
        STATS.register(eventBus);
        ATTRIBUTES.register(eventBus);
        MOB_EFFECTS.register(eventBus);
        POTIONS.register(eventBus);
        DEFERRED_REGISTERS.forEach(d -> d.register(eventBus));
    }
}
