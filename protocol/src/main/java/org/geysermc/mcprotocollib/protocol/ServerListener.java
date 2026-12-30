package org.geysermc.mcprotocollib.protocol;

import lombok.Getter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.SessionService;
import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.compression.CompressionConfig;
import org.geysermc.mcprotocollib.network.compression.ZlibCompression;
import org.geysermc.mcprotocollib.network.crypt.IVPair;
import org.geysermc.mcprotocollib.network.crypt.PublicPeerInfo;
import org.geysermc.mcprotocollib.network.crypt.SessionCommonInfo;
import org.geysermc.mcprotocollib.network.crypt.SessionKeyExchange;
import org.geysermc.mcprotocollib.network.crypt.SessionKeys;
import org.geysermc.mcprotocollib.network.event.session.ConnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.DisconnectingEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.data.ProtocolState;
import org.geysermc.mcprotocollib.protocol.data.game.RegistryEntry;
import org.geysermc.mcprotocollib.protocol.data.status.PlayerInfo;
import org.geysermc.mcprotocollib.protocol.data.status.ServerStatusInfo;
import org.geysermc.mcprotocollib.protocol.data.status.VersionInfo;
import org.geysermc.mcprotocollib.protocol.data.status.handler.ServerInfoBuilder;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundDisconnectPacket;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundKeepAlivePacket;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundUpdateTagsPacket;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundKeepAlivePacket;
import org.geysermc.mcprotocollib.protocol.packet.configuration.clientbound.ClientboundFinishConfigurationPacket;
import org.geysermc.mcprotocollib.protocol.packet.configuration.clientbound.ClientboundRegistryDataPacket;
import org.geysermc.mcprotocollib.protocol.packet.configuration.serverbound.ServerboundFinishConfigurationPacket;
import org.geysermc.mcprotocollib.protocol.packet.handshake.serverbound.ClientIntentionPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundConfigurationAcknowledgedPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.ConnectionOptionsPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.clientbound.ClientboundKeyPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.clientbound.ClientboundLoginDisconnectPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.clientbound.ClientboundLoginFinishedPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.clientbound.ClientboundSetupCompressionPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.serverbound.ServerboundHelloPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.serverbound.ServerboundKeyPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.serverbound.ServerboundLoginAcknowledgedPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.serverbound.ServerboundOptionsAppliedPacket;
import org.geysermc.mcprotocollib.protocol.packet.ping.clientbound.ClientboundPongResponsePacket;
import org.geysermc.mcprotocollib.protocol.packet.ping.serverbound.ServerboundPingRequestPacket;
import org.geysermc.mcprotocollib.protocol.packet.status.clientbound.ClientboundStatusResponsePacket;
import org.geysermc.mcprotocollib.protocol.packet.status.serverbound.ServerboundStatusRequestPacket;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Handles initial login and status requests for servers.
 */
public class ServerListener extends SessionAdapter {
    private static final Logger log = LoggerFactory.getLogger(ServerListener.class);
    private static final int DEFAULT_COMPRESSION_THRESHOLD = 256;
    private static final long KEEPALIVE_TIMEOUT_MS = 15000L;
    private static final long KEEPALIVE_TICK_INTERVAL_MS = 50;

    // Seems to only ever be set to "server"
    private static final String SERVER_NAME = "server";

    private final NbtMap networkCodec;
    private final NbtMap networkTags;

    private String username = "";
    private @Nullable KeepAliveState keepAliveState;

    @Getter
    private boolean isTransfer = false;

    private @Nullable SessionKeyExchange sessionKeyExchange;
    private @Nullable SessionKeys pendingSessionKeys;
    private @Nullable IVPair pendingIvSeeds;
    private @Nullable CompressionConfig pendingCompression;

    public ServerListener(NbtMap networkCodec, NbtMap networkTags) {
        this.networkCodec = networkCodec;
        this.networkTags = networkTags;
    }

    @Override
    public void connected(ConnectedEvent event) {
        Session session = event.getSession();
        session.setFlag(MinecraftConstants.PING_KEY, 0L);
    }

    @Override
    public void packetReceived(Session session, Packet packet) {
        MinecraftProtocol protocol = session.getPacketProtocol();
        switch (protocol.getInboundState()) {
            case HANDSHAKE -> handleHandshakePacket(session, protocol, packet);
            case LOGIN -> handleLoginPacket(session, protocol, packet);
            case STATUS -> handleStatusPacket(session, protocol, packet);
            case GAME -> handleGamePacket(session, protocol, packet);
            case CONFIGURATION -> handleConfigurationPacket(session, protocol, packet);
            case null -> throw new IllegalArgumentException("Received packet in unknown protocol state!");
        }
    }

    private void handleHandshakePacket(Session session, MinecraftProtocol protocol, Packet packet) {
        if (packet instanceof ClientIntentionPacket intentionPacket) {
            switch (intentionPacket.getIntent()) {
                case STATUS -> {
                    protocol.setOutboundState(ProtocolState.STATUS);
                    session.switchInboundState(() -> protocol.setInboundState(ProtocolState.STATUS));
                }
                case TRANSFER -> beginLogin(session, protocol, intentionPacket, true);
                case LOGIN -> beginLogin(session, protocol, intentionPacket, false);
                default -> throw new UnsupportedOperationException("Invalid client intent: " + intentionPacket.getIntent());
            }
        }
    }

    private void handleLoginPacket(Session session, MinecraftProtocol protocol, Packet packet) {
        if (packet instanceof ServerboundHelloPacket helloPacket) {
            this.username = helloPacket.getUsername();

            if (session.getFlag(MinecraftConstants.ENCRYPT_CONNECTION, true)) {
                int protocolVersion = session.getPacketProtocol().getCodec().getProtocolVersion();
                SessionKeyExchange.ServerSideFactory infoFactory = new SessionKeyExchange.ServerSideFactory(new SecureRandom(), session.getFlag(MinecraftConstants.KEY_ROTATION_PERIOD, 60) * 1000L);
                this.sessionKeyExchange = infoFactory.createServerSide(session.getChannel().id(), SERVER_NAME, protocolVersion, session.getFlag(MinecraftConstants.SHOULD_AUTHENTICATE, true));
                SessionCommonInfo commonInfo = this.sessionKeyExchange.commonInfo();
                session.send(new ClientboundKeyPacket(commonInfo.salt(), SERVER_NAME, this.sessionKeyExchange.publicKey(), commonInfo.authenticationRequested()));
            } else {
                new Thread(() -> authenticate(session, false, null)).start();
            }
        } else if (packet instanceof ServerboundKeyPacket keyPacket) {
            String clientName = Objects.requireNonNull(this.username, "Player name not initialised.");

            SessionKeys sessionKeys;
            try {
                PublicPeerInfo clientInfo = new PublicPeerInfo(keyPacket.getClientKey(), clientName);
                sessionKeys = Objects.requireNonNull(this.sessionKeyExchange, "Not in key negotiation").createSessionKeys(clientInfo);
                byte[] computedSignature = sessionKeys.computeIntegrityDigest();
                if (!MessageDigest.isEqual(computedSignature, keyPacket.getSignature())) {
                    log.warn("Signature mismatch, potential tampering detected!");
                    throw new IllegalStateException();
                }

                this.pendingIvSeeds = new IVPair(computedSignature);
            } catch (Exception e) {
                throw new IllegalStateException("Protocol error", e);
            } finally {
                this.sessionKeyExchange = null;
            }

            new Thread(() -> authenticate(session, session.getFlag(MinecraftConstants.SHOULD_AUTHENTICATE, true), sessionKeys)).start();
        } else if (packet instanceof ServerboundLoginAcknowledgedPacket) {
            if (pendingSessionKeys != null) {
                assert pendingIvSeeds != null;
                SecretKey inboundKey = pendingSessionKeys.streamBToA();
                SecretKey outboundKey = pendingSessionKeys.streamAToB();
                session.setEncryption(protocol.createEncryption(inboundKey, outboundKey, pendingIvSeeds.clientToServer(), pendingIvSeeds.serverToClient()));
                pendingSessionKeys = null;
            }
            if (pendingCompression != null) {
                session.setCompression(pendingCompression);
                pendingCompression = null;
            }

            protocol.setOutboundState(ProtocolState.CONFIGURATION);
            session.switchInboundState(() -> protocol.setInboundState(ProtocolState.CONFIGURATION));
            keepAliveState = new KeepAliveState();
            if (session.getFlag(MinecraftConstants.AUTOMATIC_KEEP_ALIVE_MANAGEMENT, true)) {
                // If keepalive state is null, lets assume there is no keepalive thread yet
                new Thread(() -> keepAlive(session)).start();
            }

            // Credit ViaVersion: https://github.com/ViaVersion/ViaVersion/blob/dev/common/src/main/java/com/viaversion/viaversion/protocols/protocol1_20_5to1_20_3/rewriter/EntityPacketRewriter1_20_5.java
            for (Map.Entry<String, Object> entry : networkCodec.entrySet()) {
                @SuppressWarnings("PatternValidation")
                NbtMap entryTag = (NbtMap) entry.getValue();
                @SuppressWarnings("PatternValidation")
                Key typeTag = Key.key(entryTag.getString("type"));
                List<NbtMap> valueTag = entryTag.getList("value", NbtType.COMPOUND);
                List<RegistryEntry> entries = new ArrayList<>();
                for (NbtMap compoundTag : valueTag) {
                    @SuppressWarnings("PatternValidation")
                    Key nameTag = Key.key(compoundTag.getString("name"));
                    int id = compoundTag.getInt("id");
                    entries.add(id, new RegistryEntry(nameTag, compoundTag.get("element")));
                }

                session.send(new ClientboundRegistryDataPacket(typeTag, entries));
            }

            Map<Key, Map<Key, int[]>> tags = new HashMap<>();
            for (Map.Entry<String, Object> entry : networkTags.entrySet()) {
                @SuppressWarnings("PatternValidation")
                Key registryKey = Key.key(entry.getKey());
                NbtMap registry = (NbtMap) entry.getValue();

                Map<Key, int[]> registryTags = new HashMap<>();
                for (String tag : registry.keySet()) {
                    @SuppressWarnings("PatternValidation")
                    Key tagKey = Key.key(tag);
                    int[] tagData = registry.getIntArray(tag);

                    registryTags.put(tagKey, tagData);
                }

                tags.put(registryKey, registryTags);
            }
            session.send(new ClientboundUpdateTagsPacket(tags));

            session.send(new ClientboundFinishConfigurationPacket());
        } else if (packet instanceof ServerboundOptionsAppliedPacket) {
            throw new IllegalStateException("Received unrequested ServerboundOptionsAppliedPacket from client");
        }
    }

    private void handleStatusPacket(Session session, MinecraftProtocol protocol, Packet packet) {
        if (packet instanceof ServerboundStatusRequestPacket) {
            ServerInfoBuilder builder = session.getFlag(MinecraftConstants.SERVER_INFO_BUILDER_KEY);
            if (builder == null) {
                builder = $ -> new ServerStatusInfo(
                        Component.text("A Minecraft Server"),
                        new PlayerInfo(0, 20, new ArrayList<>()),
                        new VersionInfo(protocol.getCodec().getMinecraftVersion(), protocol.getCodec().getProtocolVersion()),
                        null,
                        false,
                        null
                );
            }

            ServerStatusInfo info = builder.buildInfo(session);
            session.send(new ClientboundStatusResponsePacket(info));
        } else if (packet instanceof ServerboundPingRequestPacket pingRequestPacket) {
            session.send(new ClientboundPongResponsePacket(pingRequestPacket.getPingTime()));
            session.disconnect(Component.translatable("multiplayer.status.request_handled"));
        }
    }

    private void handleGamePacket(Session session, MinecraftProtocol protocol, Packet packet) {
        if (packet instanceof ServerboundKeepAlivePacket keepAlivePacket) {
            handleKeepAlive(session, keepAlivePacket);
        } else if (packet instanceof ServerboundConfigurationAcknowledgedPacket) {
            // The developer who sends ClientboundStartConfigurationPacket needs to setOutboundState to CONFIGURATION
            // after sending the packet. We can't do it in this class because it needs to be a method call right after it was sent.
            // Using nettys event loop to change outgoing state may cause differences to vanilla.
            session.switchInboundState(() -> protocol.setInboundState(ProtocolState.CONFIGURATION));
            keepAliveState = new KeepAliveState();
        } else if (packet instanceof ServerboundPingRequestPacket pingRequestPacket) {
            session.send(new ClientboundPongResponsePacket(pingRequestPacket.getPingTime()));
        }
    }

    private void handleConfigurationPacket(Session session, MinecraftProtocol protocol, Packet packet) {
        if (packet instanceof ServerboundKeepAlivePacket keepAlivePacket) {
            handleKeepAlive(session, keepAlivePacket);
        } else if (packet instanceof ServerboundFinishConfigurationPacket) {
            protocol.setOutboundState(ProtocolState.GAME);
            session.switchInboundState(() -> protocol.setInboundState(ProtocolState.GAME));
            keepAliveState = new KeepAliveState();
            ServerLoginHandler handler = session.getFlag(MinecraftConstants.SERVER_LOGIN_HANDLER_KEY);
            if (handler != null) {
                handler.loggedIn(session);
            }
        }
    }

    private void handleKeepAlive(Session session, ServerboundKeepAlivePacket keepAlivePacket) {
        KeepAliveState currentKeepAliveState = this.keepAliveState;
        if (currentKeepAliveState != null) {
            if (currentKeepAliveState.keepAlivePending && keepAlivePacket.getPingId() == currentKeepAliveState.keepAliveChallenge) {
                currentKeepAliveState.keepAlivePending = false;
                session.setFlag(MinecraftConstants.PING_KEY, System.currentTimeMillis() - currentKeepAliveState.keepAliveTime);
            } else {
                session.disconnect(Component.translatable("disconnect.timeout"));
            }
        }
    }

    private void beginLogin(Session session, MinecraftProtocol protocol, ClientIntentionPacket packet, boolean transferred) {
        isTransfer = transferred;
        protocol.setOutboundState(ProtocolState.LOGIN);
        Boolean acceptsTransfersFlag = session.getFlag(MinecraftConstants.ACCEPT_TRANSFERS_KEY);
        if (transferred && (acceptsTransfersFlag == null || !acceptsTransfersFlag)) {
            session.disconnect(Component.translatable("multiplayer.disconnect.transfers_disabled"));
        } else if (packet.getProtocolVersion() > protocol.getCodec().getProtocolVersion()) {
            session.disconnect(Component.translatable("multiplayer.disconnect.incompatible", Component.text(protocol.getCodec().getMinecraftVersion())));
        } else if (packet.getProtocolVersion() < protocol.getCodec().getProtocolVersion()) {
            session.disconnect(Component.translatable("multiplayer.disconnect.outdated_client", Component.text(protocol.getCodec().getMinecraftVersion())));
        } else {
            session.switchInboundState(() -> protocol.setInboundState(ProtocolState.LOGIN));
        }
    }

    @Override
    public void disconnecting(DisconnectingEvent event) {
        Session session = event.getSession();
        MinecraftProtocol protocol = session.getPacketProtocol();
        if (protocol.getOutboundState() == ProtocolState.LOGIN) {
            session.send(new ClientboundLoginDisconnectPacket(event.getReason()));
        } else if (protocol.getOutboundState() == ProtocolState.GAME) {
            session.send(new ClientboundDisconnectPacket(event.getReason()));
        }
    }

    private void authenticate(Session session, boolean shouldAuthenticate, @Nullable SessionKeys sessionKeys) {
        GameProfile profile;
        if (shouldAuthenticate && sessionKeys != null) {
            SessionService sessionService = session.getFlag(MinecraftConstants.SESSION_SERVICE_KEY, new SessionService());
            try {
                profile = sessionService.getProfileByServer(username, sessionKeys.computeKeysAuthenticationDigest());
            } catch (IOException e) {
                session.disconnect(Component.translatable("multiplayer.disconnect.authservers_down"), e);
                return;
            }

            if (profile == null) {
                session.disconnect(Component.translatable("multiplayer.disconnect.unverified_username"));
                return;
            }
        } else {
            profile = new GameProfile(UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes()), username);
        }

        session.setFlag(MinecraftConstants.PROFILE_KEY, profile);

        this.pendingSessionKeys = sessionKeys;

        int threshold = session.getFlag(MinecraftConstants.SERVER_COMPRESSION_THRESHOLD, DEFAULT_COMPRESSION_THRESHOLD);
        if (threshold >= 0) {
            session.send(new ClientboundSetupCompressionPacket(threshold));
            pendingCompression = new CompressionConfig(threshold, new ZlibCompression(), true);
        }

        UUID sessionId = session.getFlagSupplied(MinecraftConstants.SERVER_SESSION_ID, UUID::randomUUID);
        session.send(new ClientboundLoginFinishedPacket(profile, sessionId,
            ConnectionOptionsPacket.create(sessionKeys != null, threshold >= 0)));
    }

    private void keepAlive(Session session) {
        while (session.isConnected()) {
            KeepAliveState currentKeepAliveState = this.keepAliveState;
            if (currentKeepAliveState != null) {
                if (currentKeepAliveState.hasTimedOut()) {
                    if (currentKeepAliveState.isPending()) {
                        session.disconnect(Component.translatable("disconnect.timeout"));
                        break;
                    }

                    long challenge = currentKeepAliveState.generateChallenge();
                    session.send(new ClientboundKeepAlivePacket(challenge));
                }
            }

            // TODO: Implement proper tick loop rather than sleeping
            try {
                Thread.sleep(KEEPALIVE_TICK_INTERVAL_MS);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private static class KeepAliveState {
        private boolean keepAlivePending;
        private long keepAliveChallenge;
        private long keepAliveTime = System.currentTimeMillis();

        public boolean hasTimedOut() {
            return System.currentTimeMillis() - this.keepAliveTime >= KEEPALIVE_TIMEOUT_MS;
        }

        public boolean isPending() {
            return this.keepAlivePending;
        }

        public long generateChallenge() {
            long time = System.currentTimeMillis();
            this.keepAlivePending = true;
            this.keepAliveChallenge = time;
            this.keepAliveTime = time;
            return time;
        }
    }
}
