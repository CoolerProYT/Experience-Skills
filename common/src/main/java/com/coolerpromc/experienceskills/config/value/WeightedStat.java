package com.coolerpromc.experienceskills.config.value;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

public record WeightedStat(ResourceLocation stat, double weight){
    public static final Codec<WeightedStat> CODEC = RecordCodecBuilder.create(i -> i.group(
        ResourceLocation.CODEC.fieldOf("stat").forGetter(WeightedStat::stat),
        Codec.DOUBLE.optionalFieldOf("weight", 1.0).forGetter(WeightedStat::weight)
    ).apply(i, WeightedStat::new));
}
