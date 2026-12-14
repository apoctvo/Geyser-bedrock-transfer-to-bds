package dev.seiken.bdstransfer;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.connection.GeyserConnection;

import java.util.List;
import java.util.Locale;

public final class BdsCommand implements SimpleCommand {

    private static final String PERM_OTHERS = "bds.others";

    private final ProxyServer proxy;
    private final String host;
    private final int port;

    public BdsCommand(ProxyServer proxy, String host, int port) {
        this.proxy = proxy;
        this.host = host;
        this.port = port;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] args = invocation.arguments();

        Player target;
        if (args.length == 0) {
            if (!(source instanceof Player self)) {
                msg(source, "Dari console harus pakai: /bds <player>", NamedTextColor.RED);
                return;
            }
            target = self;
        } else {
            if (!source.hasPermission(PERM_OTHERS)) {
                msg(source, "Lo nggak punya izin buat transfer pemain lain.", NamedTextColor.RED);
                return;
            }
            target = proxy.getPlayer(args[0]).orElse(null);
            if (target == null) {
                msg(source, "Pemain '" + args[0] + "' nggak online.", NamedTextColor.RED);
                return;
            }
        }

        GeyserConnection connection = GeyserApi.api().connectionByUuid(target.getUniqueId());
        if (connection == null) {
            String who = target == source ? "Lo" : target.getUsername();
            msg(source, who + " pemain Java, BDS cuma bisa dimasukin pemain Bedrock.", NamedTextColor.RED);
            return;
        }

        boolean ok;
        try {
            ok = connection.transfer(host, port);
        } catch (IllegalArgumentException e) {
            msg(source, "Alamat/port BDS di config nggak valid.", NamedTextColor.RED);
            return;
        }

        if (!ok) {
            msg(source, "Transfer gagal.", NamedTextColor.RED);
            return;
        }
        if (target != source) {
            msg(source, target.getUsername() + " lagi dipindahin ke BDS.", NamedTextColor.GREEN);
        } else {
            msg(source, "Dipindahin ke BDS...", NamedTextColor.GREEN);
        }
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        // /bds buat diri sendiri boleh semua orang. Target lain dicek di execute().
        return true;
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        if (!invocation.source().hasPermission(PERM_OTHERS)) {
            return List.of();
        }
        String[] args = invocation.arguments();
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        return proxy.getAllPlayers().stream()
                .filter(p -> GeyserApi.api().isBedrockPlayer(p.getUniqueId()))
                .map(Player::getUsername)
                .filter(n -> n.toLowerCase(Locale.ROOT).startsWith(prefix))
                .toList();
    }

    private static void msg(CommandSource source, String text, NamedTextColor color) {
        source.sendMessage(Component.text(text, color));
    }
}
