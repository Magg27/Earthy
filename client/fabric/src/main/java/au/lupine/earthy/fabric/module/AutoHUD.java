package au.lupine.earthy.fabric.module;

import au.lupine.earthy.fabric.EarthyFabric;
import au.lupine.earthy.fabric.object.base.Module;
import au.lupine.earthy.fabric.object.config.Config;
import au.lupine.earthy.fabric.object.wrapper.HUDType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.slf4j.Logger;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static au.lupine.earthy.fabric.object.config.Config.server;

public final class AutoHUD extends Module {
    private static AutoHUD instance;
    private static final Logger logger = EarthyFabric.getLogger();

    private AutoHUD() {}

    public static AutoHUD getInstance() {
        if (instance == null) instance = new AutoHUD();
        return instance;
    }

    @Override
    public void enable() {
        Session session = Session.getInstance();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

            scheduler.schedule(() -> {
                if (!session.isPlayerOnEarthMC()) {
                    logger.warn("[AutoHUD] Player not on EMC!");
                    scheduler.shutdown();
                    return;
                }
                if (session.isPlayerInHubWorld()) {
                    logger.warn("[AutoHUD] Player not on " + server.substring(0,1).toUpperCase() + server.substring(1) + "!");
                    scheduler.shutdown();
                    return;
                }

                HUDType hud = Config.autoHUD;
                if (hud == HUDType.NONE) {
                    logger.warn("[AutoHUD] HUD is None");
                    scheduler.shutdown();
                    return;
                }

                handler.sendCommand(hud.getCommand());
                scheduler.shutdown();
                logger.info("[AutoHUD] Sent the command");
            }, 6L, TimeUnit.SECONDS);
        });
    }
}
