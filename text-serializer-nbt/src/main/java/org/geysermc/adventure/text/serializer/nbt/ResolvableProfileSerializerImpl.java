package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;

import java.util.List;
import java.util.Locale;

final class ResolvableProfileSerializerImpl {

    static PlayerHeadObjectContents deserialize(Object object, boolean hat) {
        return switch (object) {
            case String name -> ObjectContents.playerHead(name).toBuilder().hat(hat).build();
            case NbtMap map -> {
                PlayerHeadObjectContents.Builder builder = ObjectContents.playerHead();
                map.listenForString("name", builder::name);
                map.listenForIntArray("id", array -> builder.id(NbtUtil.deserializeUUID(array)));
                map.listenForString("texture", texture -> builder.texture(Key.key(texture)));

                if (map.get("properties") instanceof NbtMap properties) {
                    for (String name : properties.keySet()) {
                        for (String value : properties.getList(name, NbtType.STRING)) {
                            builder.profileProperty(PlayerHeadObjectContents.property(name, value));
                        }
                    }
                } else {
                    map.listenForList("properties", NbtType.COMPOUND, properties -> properties.stream()
                        .map(ResolvableProfileSerializerImpl::deserializeProfileProperty).forEach(builder::profileProperty));
                }
                String model = map.getString("model", null);
                yield new NbtPlayerHead(builder.hat(hat).build(),
                        map.containsKey("cape") ? Key.key(map.getString("cape")) : null,
                        map.containsKey("elytra") ? Key.key(map.getString("elytra")) : null,
                        model == null ? null : NbtPlayerHead.Model.valueOf(model.toUpperCase(Locale.ROOT))).asContents();
            }
            default -> throw new IllegalArgumentException("Don't know how to parse resolvable profile: " + object);
        };
    }

    static NbtMap serialize(PlayerHeadObjectContents contents) {
        NbtPlayerHead head = NbtPlayerHead.from(contents);
        PlayerHeadObjectContents profile = head.profile();
        NbtMapBuilder builder = NbtMap.builder();
        NbtUtil.checkNonNull(profile.name(), name -> builder.putString("name", name));
        NbtUtil.checkNonNull(profile.id(), uuid -> builder.putIntArray("id", NbtUtil.serializeUUID(uuid)));
        NbtUtil.checkNonNull(profile.texture(), texture -> builder.putString("texture", texture.asString()));

        NbtUtil.checkNonNull(head.cape(), cape -> builder.putString("cape", cape.asString()));
        NbtUtil.checkNonNull(head.elytra(), elytra -> builder.putString("elytra", elytra.asString()));
        NbtUtil.checkNonNull(head.model(), model -> builder.putString("model", model.name().toLowerCase(Locale.ROOT)));
        List<NbtMap> properties = profile.profileProperties().stream().map(ResolvableProfileSerializerImpl::serializeProfileProperty).toList();
        if (!properties.isEmpty()) {
            builder.putList("properties", NbtType.COMPOUND, properties);
        }

        return builder.build();
    }

    private static PlayerHeadObjectContents.ProfileProperty deserializeProfileProperty(NbtMap map) {
        String name = map.getString("name");
        String value = map.getString("value");
        String signature = map.getString("signature", null);
        return PlayerHeadObjectContents.property(name, value, signature);
    }

    private static NbtMap serializeProfileProperty(PlayerHeadObjectContents.ProfileProperty property) {
        NbtMapBuilder builder = NbtMap.builder();
        builder.putString("name", property.name());
        builder.putString("value", property.value());
        NbtUtil.checkNonNull(property.signature(), signature -> builder.putString("signature", signature));
        return builder.build();
    }
}
