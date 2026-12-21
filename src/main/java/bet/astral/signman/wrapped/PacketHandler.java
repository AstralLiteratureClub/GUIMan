package bet.astral.signman.wrapped;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.Getter;
import net.minecraft.network.protocol.Packet;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class PacketHandler extends ChannelDuplexHandler {
	@Getter
	private final JavaPlugin plugin;
	private final boolean async;
	protected static final Map<UUID, Predicate<Packet<?>>> PACKET_HANDLERS = new HashMap<>();
	private final Player p;
	public

	PacketHandler(JavaPlugin plugin, boolean async, Player p) {
		this.plugin = plugin;
		this.async = async;
		this.p = p;
	}

	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		if (!(msg instanceof Packet<?> packet)) {
			super.channelRead(ctx, msg);
			return;
		}

		Predicate<Packet<?>> handler = PACKET_HANDLERS.get(p.getUniqueId());
		if (handler != null) {
			Consumer<ScheduledTask> task = t->{
				boolean success = handler.test(packet);
				if (success)
					PACKET_HANDLERS.remove(p.getUniqueId());
			};
			if (async){
				Bukkit.getAsyncScheduler()
						.runNow(plugin,
								task
								);
			} else {
				p.getScheduler().run(plugin, task, null);
			}
			PacketInjector.removeInjector(p);
		}

		super.channelRead(ctx, msg); // Perform default actions done by the duplex handler
	}

	public boolean async() {
		return async;
	}

	public Player getTarget() {
		return p;
	}
}
