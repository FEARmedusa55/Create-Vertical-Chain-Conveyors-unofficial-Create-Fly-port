package com.osyris.verticalchainconveyors;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/** config/verticalchainconveyors.properties. The server's value applies to everyone on it. */
public final class VCCConfig {
    private static final String KEY = "allowSteepMixedAxisConnections";

    private static boolean localAllowSteep;
    private static volatile Boolean serverAllowSteep;

    private VCCConfig() {}

    static void load() {
        Path file = FabricLoader.getInstance().getConfigDir()
                .resolve(VerticalChainConveyors.MOD_ID + ".properties");
        Properties properties = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    properties.load(reader);
                }
                localAllowSteep = Boolean.parseBoolean(properties.getProperty(KEY, "false"));
                return;
            }
            properties.setProperty(KEY, "false");
            try (Writer writer = Files.newBufferedWriter(file)) {
                properties.store(writer, "Allow links between conveyors on different axes even when the chain leaves\n"
                        + "either wheel more than 67.5 degrees out of that wheel's plane.");
            }
        } catch (IOException e) {
            VerticalChainConveyors.LOGGER.warn("Could not read or write {}", file, e);
        }
    }

    /** Client only: the value received from the server, or null after leaving it. */
    public static void setServerValue(Boolean value) {
        serverAllowSteep = value;
    }

    /** For the connection preview, which runs on the client. */
    public static boolean allowSteepMixedAxisConnectionsOnClient() {
        Boolean server = serverAllowSteep;
        return server != null ? server : localAllowSteep;
    }

    /** For the server-side check of a connection packet. */
    public static boolean allowSteepMixedAxisConnectionsOnServer() {
        return localAllowSteep;
    }
}
