package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.BinaryTagIO;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.TagStringIO;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.event.ClickEvent;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

final class ClickEventSerializerImpl {

    static ClickEvent<?> deserialize(NbtMap map) {
        ClickEvent.Action<?> action = ClickEvent.Action.NAMES.valueOrThrow(map.getString("action"));

        // switch case will intentionally break compile with new actions
        return switch (action) {
            case ClickEvent.Action.OpenUrl ignored -> ClickEvent.openUrl(map.getString("url"));
            case ClickEvent.Action.OpenFile ignored -> ClickEvent.openFile(map.getString("path"));
            case ClickEvent.Action.RunCommand ignored -> ClickEvent.runCommand(map.getString("command"));
            case ClickEvent.Action.SuggestCommand ignored -> ClickEvent.suggestCommand(map.getString("command"));
            case ClickEvent.Action.ChangePage ignored -> ClickEvent.changePage(map.getInt("page"));
            case ClickEvent.Action.CopyToClipboard ignored -> ClickEvent.copyToClipboard(map.getString("value"));
            case ClickEvent.Action.ShowDialog ignored -> {
                Object tag = map.get("dialog");
                if (tag instanceof String reference) {
                    yield ClickEvent.showDialog(new NbtDialog(Key.key(reference)));
                } else if (tag instanceof NbtMap inline) {
                    yield ClickEvent.showDialog(new NbtDialog(inline));
                }
                throw new IllegalArgumentException("Expected \"dialog\" of \"show_dialog\" click event to be a string reference or compound tag, got: " + tag.getClass());
            }
            case ClickEvent.Action.Custom ignored -> {
                Key id = Key.key(map.getString("id"));
                Object payload = map.get("payload");
                yield payload != null ? ClickEvent.custom(id, deserializePayload(payload)) : ClickEvent.custom(id);
            }
        };
    }

    static NbtMap serialize(ClickEvent<?> event) {
        NbtMapBuilder builder = NbtMap.builder();
        builder.putString("action", event.action().name());
        ClickEvent.Payload payload = event.payload();

        // switch case will intentionally break compile with new actions
        return switch (event.action()) {
            case ClickEvent.Action.OpenUrl ignored -> builder.putString("url", asText(payload)).build();
            case ClickEvent.Action.OpenFile ignored -> builder.putString("path", asText(payload)).build();
            case ClickEvent.Action.RunCommand ignored -> builder.putString("command", asText(payload)).build();
            case ClickEvent.Action.SuggestCommand ignored -> builder.putString("command", asText(payload)).build();
            case ClickEvent.Action.ChangePage ignored -> builder.putInt("page", asInt(payload)).build();
            case ClickEvent.Action.CopyToClipboard ignored -> builder.putString("value", asText(payload)).build();
            case ClickEvent.Action.ShowDialog ignored -> {
                ClickEvent.Payload.Dialog dialogPayload = (ClickEvent.Payload.Dialog) payload;
                if (dialogPayload.dialog() instanceof NbtDialog(Optional<Key> reference, Optional<NbtMap> inline)) {
                    reference.ifPresent(key -> builder.putString("dialog", key.asString()));
                    inline.ifPresent(map -> builder.putCompound("dialog", map));
                } else {
                    throw new IllegalArgumentException("Unable to encode \"show_dialog\" click event with DialogLike that is not an NbtDialog");
                }
                yield builder.build();
            }
            case ClickEvent.Action.Custom ignored -> {
                ClickEvent.Payload.Custom customPayload = (ClickEvent.Payload.Custom) payload;
                builder.putString("id", customPayload.key().asString());

                if (customPayload.nbt() != null) {
                    builder.put("payload", serializePayload(customPayload.nbt()));
                }
                yield builder.build();
            }
        };
    }

    // Wrap the value for Adventure's compound-root binary IO. The payload itself can be any tag.
    private static BinaryTagHolder deserializePayload(Object payload) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            try (var writer = NbtUtils.createWriter(bytes)) {
                NbtMapBuilder wrapper = NbtMap.builder();
                wrapper.put("payload", payload);
                writer.writeTag(wrapper.build());
            }
            CompoundBinaryTag root = BinaryTagIO.reader().read(new ByteArrayInputStream(bytes.toByteArray()));
            return BinaryTagHolder.binaryTagHolder(TagStringIO.tagStringIO().asString(root.get("payload")));
        } catch (IOException e) {
            throw new IllegalArgumentException("Unable to read custom click payload", e);
        }
    }

    private static Object serializePayload(BinaryTagHolder payload) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            CompoundBinaryTag root = CompoundBinaryTag.builder().put("payload", TagStringIO.tagStringIO().asTag(payload.string())).build();
            BinaryTagIO.writer().write(root, bytes);
            try (var reader = NbtUtils.createReader(new ByteArrayInputStream(bytes.toByteArray()))) {
                return ((NbtMap) reader.readTag()).get("payload");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid custom click payload", e);
        }
    }

    private static String asText(ClickEvent.Payload payload) {
        return ((ClickEvent.Payload.Text) payload).value();
    }

    private static int asInt(ClickEvent.Payload payload) {
        return ((ClickEvent.Payload.Int) payload).integer();
    }
}
