package work.lclpnet.ruler.cmd;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;
import work.lclpnet.ruler.Ruler;

/**
 * Permission nodes of the ruler mod, backed by vanilla {@link Permission.Atom}s.
 */
public final class RulerPermissions {

    private RulerPermissions() {}

    public static void register() {
        Registry.register(BuiltInRegistries.PERMISSION_CHECK_TYPE, Ruler.identifier("node_or_level"), NodeOrLevel.MAP_CODEC);
    }

    /**
     * Creates a permission node of this mod, e.g. {@code ruler:command.rule.set}.
     * @param suffix The path of the node. Must be a valid identifier path.
     * @return The permission.
     */
    public static Permission.Atom permission(String suffix) {
        return Permission.Atom.create(Ruler.identifier(suffix));
    }

    /**
     * Creates a check that passes if the source has the given permission node or the given op level.
     * @param suffix The path of the node.
     * @param level The op level that also grants access.
     * @return The permission check.
     */
    public static PermissionCheck nodeOrLevel(String suffix, PermissionLevel level) {
        return new NodeOrLevel(permission(suffix), level);
    }

    public record NodeOrLevel(Permission node, PermissionLevel level) implements PermissionCheck {

        public static final MapCodec<NodeOrLevel> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Permission.CODEC.fieldOf("node").forGetter(NodeOrLevel::node),
                PermissionLevel.CODEC.fieldOf("level").forGetter(NodeOrLevel::level)
        ).apply(i, NodeOrLevel::new));

        @Override
        public boolean check(PermissionSet source) {
            return source.hasPermission(node) || source.hasPermission(new Permission.HasCommandLevel(level));
        }

        @Override
        public MapCodec<? extends PermissionCheck> codec() {
            return MAP_CODEC;
        }
    }

    /**
     * Converts a rule identifier into a valid permission path segment, e.g. {@code ruler:fluid_flow -> ruler.fluid_flow}.
     * @param id The rule identifier.
     * @return The path segment.
     */
    public static String segment(Identifier id) {
        return id.getNamespace() + "." + id.getPath();
    }
}
