package com.shinoow.abyssalcraft.common.util;

import com.shinoow.abyssalcraft.AbyssalCraft;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 按服务端 tick 延后执行的任务队列，对应原作 {@code lib.util.Scheduler} / {@code ScheduledProcess}。
 * <p>原作 ODB 爆炸要"分帧"拆方块（每 1000 个内圈方块一帧、每 100 个外圈方块一帧），
 * 一次做完会卡死服务器 tick，所以这里保留同样的分帧语义。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class DelayedTasks {

    private record Task(int delay, long seq, Runnable run) {}

    private static final List<Task> TASKS = new ArrayList<>();
    private static long seqCounter;

    private DelayedTasks() {}

    /** 延后 {@code delay} tick 执行。{@code delay <= 0} 表示下一 tick 执行。 */
    public static void schedule(int delay, Runnable run) {
        TASKS.add(new Task(Math.max(1, delay), seqCounter++, run));
    }

    /** 立即执行的任务数（探针用来看队列是否排空）。 */
    public static int pending() {
        return TASKS.size();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (TASKS.isEmpty()) {
            return;
        }
        List<Task> due = new ArrayList<>();
        List<Task> keep = new ArrayList<>();
        for (Task task : TASKS) {
            if (task.delay() <= 1) {
                due.add(task);
            } else {
                keep.add(new Task(task.delay() - 1, task.seq(), task.run()));
            }
        }
        TASKS.clear();
        TASKS.addAll(keep);
        // 按排入顺序执行，单帧内抛异常不影响其它任务
        for (Task task : due) {
            try {
                task.run().run();
            } catch (Exception e) {
                AbyssalCraft.LOGGER.error("Delayed task failed", e);
            }
        }
    }

    /** 仅探针使用：清空未执行的队列。 */
    public static void clear() {
        TASKS.clear();
    }
}
