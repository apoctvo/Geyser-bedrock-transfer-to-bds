package dev.seiken.bdstransfer;

import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@Plugin(
        id = "bdstransfer",
        name = "BdsTransfer",
        version = "1.0.0",
        authors = {"Seiken"},
        dependencies = {@Dependency(id = "geyser")}
)
public class BdsTransfer {

    private final ProxyServer proxy;
    private final Logger logger;
    private final Path dataDirectory;

    @Inject
    public BdsTransfer(ProxyServer proxy, Logger logger, @DataDirectory Path dataDirectory) {
        this.proxy = proxy;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        Properties config = loadConfig();
        String host = config.getProperty("bds-host", "127.0.0.1").trim();
        int port;
        try {
            port = Integer.parseInt(config.getProperty("bds-port", "19132").trim());
        } catch (NumberFormatException e) {
            logger.error("bds-port di config.properties bukan angka, pakai 19132");
            port = 19132;
        }

        CommandManager commandManager = proxy.getCommandManager();
        CommandMeta meta = commandManager.metaBuilder("bds").plugin(this).build();
        commandManager.register(meta, new BdsCommand(proxy, host, port));
        logger.info("BdsTransfer aktif, tujuan BDS: {}:{}", host, port);
    }

    private Properties loadConfig() {
        Properties props = new Properties();
        Path file = dataDirectory.resolve("config.properties");
        try {
            Files.createDirectories(dataDirectory);
            if (Files.notExists(file)) {
                Properties defaults = new Properties();
                defaults.setProperty("bds-host", "127.0.0.1");
                defaults.setProperty("bds-port", "19132");
                try (OutputStream out = Files.newOutputStream(file)) {
                    defaults.store(out, "Alamat dan port UDP BDS (alamat publik yang bisa dijangkau client Bedrock)");
                }
            }
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
            }
        } catch (IOException e) {
            logger.error("Gagal baca/tulis config.properties", e);
        }
        return props;
    }
}
