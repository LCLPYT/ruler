package work.lclpnet.ruler.cmd.arg;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

public class WorldSuggestionProvider implements ServerOnlyCustomSuggestion {

    private static final DynamicCommandExceptionType INVALID_DIMENSION_EXCEPTION = new DynamicCommandExceptionType(id -> Component.translatable("argument.dimension.invalid", id));
    private final Predicate<ServerLevel> predicate;

    public WorldSuggestionProvider() {
        this(world -> true);
    }

    public WorldSuggestionProvider(Predicate<ServerLevel> predicate) {
        this.predicate = predicate;
    }

    @Override
    public CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        for (var key : server.levelKeys()) {
            ServerLevel world = server.getLevel(key);
            if (world == null) continue;

            if (predicate.test(world)) {
                builder.suggest(key.identifier().toString());
            }
        }

        return builder.buildFuture();
    }

    @NotNull
    public static ServerLevel getWorld(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException {
        Identifier worldId = IdentifierArgument.getId(ctx, name);

        CommandSourceStack source = ctx.getSource();
        MinecraftServer server = source.getServer();

        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, worldId);

        ServerLevel world = server.getLevel(key);

        if (world == null) {
            throw INVALID_DIMENSION_EXCEPTION.create(worldId);
        }

        return world;
    }
}
