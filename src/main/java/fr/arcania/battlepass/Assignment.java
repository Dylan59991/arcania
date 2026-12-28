package fr.arcania.battlepass;

import java.util.Arrays;

/** Attribution figée. L'horloge est exprimée en secondes UTC du serveur. */
public final class Assignment {
    final Mission mission;
    final long assigned;
    final long expires;
    final int[] progress;
    long deadline;
    boolean claimed;
    boolean tracked;

    Assignment(Mission mission, long now, long expires) {
        this.mission = mission;
        this.assigned = now;
        this.expires = expires;
        progress = new int[mission.objectives().size()];
    }

    boolean complete() {
        for (int i = 0; i < progress.length; i++)
            if (progress[i] < mission.objectives().get(i).count()) return false;
        return true;
    }

    void resetTimer(long now) {
        if (deadline > 0 && now >= deadline && !complete()) {
            Arrays.fill(progress, 0);
            deadline = 0;
        }
    }

    boolean record(String key, int amount, long now) {
        if (now < assigned || now >= expires || amount <= 0 || claimed || complete()) return false;
        resetTimer(now);
        for (int i = 0; i < progress.length; i++) {
            Mission.Goal goal = mission.objectives().get(i);
            if (progress[i] >= goal.count()) continue;
            if (goal.key().equals(key)) {
                if (deadline == 0 && mission.timer_minutes() > 0)
                    deadline = Math.min(expires, now + 60L * mission.timer_minutes());
                progress[i] += Math.min(amount, goal.count() - progress[i]);
                return true;
            }
            if (mission.mode().equals("sequence")) return false;
        }
        return false;
    }
}
