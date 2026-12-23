package com.shinoow.abyssalcraft.api.energy.disruption;

import java.util.ArrayList;
import java.util.List;

import com.mojang.logging.LogUtils;
import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.event.ACDisruptionEvent;
import com.shinoow.abyssalcraft.common.network.DisruptionPayload;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.network.PacketDistributor;

import org.slf4j.Logger;

/**
 * 能量扰乱注册表与抽签器（原作 {@code DisruptionHandler}）。
 * <p>
 * 抽签规则照抄原作 {@code getRandomDisruption}：
 * <ul>
 *   <li>操纵器没有神祇 → 只从「不绑定神祇」的条目里抽；</li>
 *   <li>操纵器有神祇 → 从「该神祇的条目 + 不绑定神祇的条目」里抽。</li>
 * </ul>
 * 也就是说绑定神祇的条目是<b>额外</b>加的池子，不会挤掉通用条目。
 * <p>
 * 原作还有 {@code DisruptionEvent}（可被其它 mod 取消的 Forge 事件）与 {@code sendDisruption}
 * （按维度把扰乱名字广播给客户端）。两者都在本类里复刻：事件是 {@link ACDisruptionEvent}，
 * 广播是 {@link DisruptionPayload}。
 */
public class DisruptionHandler {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final DisruptionHandler INSTANCE = new DisruptionHandler();

    private final List<DisruptionEntry> disruptions = new ArrayList<>();

    private DisruptionHandler() {}

    public static DisruptionHandler instance() {
        return INSTANCE;
    }

    /** 注册一条扰乱；同名重复注册只记日志、不覆盖（原作行为）。 */
    public void registerDisruption(DisruptionEntry disruption) {
        for (DisruptionEntry entry : disruptions) {
            if (entry.getUnlocalizedName().equals(disruption.getUnlocalizedName())) {
                LOGGER.error("Disruption Entry already registered: {}", disruption.getUnlocalizedName());
                return;
            }
        }
        disruptions.add(disruption);
    }

    /** 仅探针使用：清空注册表，方便用单条自定义条目验证抽签/取消语义。 */
    public void clearForTesting() {
        disruptions.clear();
    }

    public List<DisruptionEntry> getDisruptions() {
        return disruptions;
    }

    /**
     * 按名取条目。允许带 {@code ac.disruption.} 前缀。
     *
     * @return 找不到时返回 {@code null}
     */
    public DisruptionEntry disruptionFromName(String name) {
        if (name.startsWith(DisruptionEntry.PREFIX)) {
            name = name.substring(DisruptionEntry.PREFIX.length());
        }
        for (DisruptionEntry dis : disruptions) {
            if (dis.getUnlocalizedName().substring(DisruptionEntry.PREFIX.length()).equals(name)) {
                return dis;
            }
        }
        return null;
    }

    /** 按神祇从候选池里均匀抽一条；池为空时返回 {@code null}。 */
    public DisruptionEntry getRandomDisruption(DeityType deity, RandomSource random) {
        List<DisruptionEntry> candidates = new ArrayList<>();
        if (deity == null) {
            for (DisruptionEntry entry : disruptions) {
                if (entry.getDeity() == null) {
                    candidates.add(entry);
                }
            }
        } else {
            for (DisruptionEntry entry : disruptions) {
                if (entry.getDeity() == deity || entry.getDeity() == null) {
                    candidates.add(entry);
                }
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    /**
     * 抽一条并执行。顺序照抄原作：
     * <ol>
     *   <li>先抽签；</li>
     *   <li>post {@link ACDisruptionEvent}，<b>被取消就不执行效果</b>；</li>
     *   <li>不管取消与否，都按维度广播 {@link DisruptionPayload} 给客户端（原作
     *       {@code sendDisruption} 写在 if 之外）。</li>
     * </ol>
     */
    public void generateDisruption(DeityType deity, ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        DisruptionEntry disruption = getRandomDisruption(deity, level.getRandom());
        if (disruption == null) {
            return;
        }
        ACDisruptionEvent event = new ACDisruptionEvent(deity, level, pos,
                new ArrayList<>(players), disruption);
        event = net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        if (!event.isCanceled()) {
            disruption.disrupt(level, pos, players);
        }
        PacketDistributor.sendToPlayersInDimension(level, new DisruptionPayload(
                deity != null ? deity.toString() : "",
                disruption.getUnlocalizedName().substring(DisruptionEntry.PREFIX.length()),
                pos));
    }
}
