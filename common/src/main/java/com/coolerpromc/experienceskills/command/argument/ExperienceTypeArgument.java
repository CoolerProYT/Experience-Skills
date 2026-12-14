package com.coolerpromc.experienceskills.command.argument;

import com.coolerpromc.experienceskills.api.type.ExperienceType;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class ExperienceTypeArgument implements SerializableArgument.ContextFree<ExperienceType> {
    public static final ExperienceTypeArgument INSTANCE = new ExperienceTypeArgument();
    public static final SerializableArgument.Type<ExperienceTypeArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    private static final Dynamic2CommandExceptionType INVALID_ENUM = new Dynamic2CommandExceptionType(
        (found, constants) -> Component.translatableWithFallback("commands.experienceskills.arguments.enum.invalid", Language.getInstance().getOrDefault("commands.experienceskills.arguments.enum.invalid"), constants, found));

    private ExperienceTypeArgument() {
    }

    public static ArgumentType<ExperienceType> experienceType() {
        return INSTANCE.toBrigadier();
    }

    public static ExperienceType getExperienceType(final CommandContext<?> context, final String name){
        return context.getArgument(name, ExperienceType.class);
    }

    private static Stream<String> names() {
        return ExperienceType.ALL.stream().filter(ExperienceType::isEnabled).filter(type -> !type.getSerializedName().equals("vanilla")).map(StringRepresentable::getSerializedName);
    }

    @Override
    public SerializableArgument.Type<ExperienceTypeArgument> type() {
        return TYPE;
    }

    @Override
    public ExperienceType parse(StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        return ExperienceType.byName(name).orElseThrow(() -> INVALID_ENUM.createWithContext(reader, name, Arrays.toString(names().toArray())));
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return SuggestionContext.suggest(names(), builder);
    }

    @Override
    public Collection<String> getExamples() {
        return names().toList();
    }
}
