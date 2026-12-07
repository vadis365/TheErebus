package erebus.world.feature.misc.config;

import net.minecraft.core.Direction;

final class BasinShape {
    private static final int WIDTH = 16;
    private static final int HEIGHT = 8;

    private BasinShape() {}

    static boolean hasConnectedFluid(boolean[] cavity, int surfaceLayer) {
        int fluidCount = 0;
        int first = -1;
        for (int cell = 0; cell < cavity.length; cell++) {
            if (cavity[cell] && cell % HEIGHT <= surfaceLayer) {
                first = cell;
                fluidCount++;
            }
        }
        if (first < 0) return false;

        var directions = Direction.values();
        var visited = new boolean[cavity.length];
        var queue = new int[fluidCount];
        visited[first] = true;
        queue[0] = first;
        int reached = 1;
        for (int head = 0; head < reached; head++) {
            int cell = queue[head];
            int x = cell / (WIDTH * HEIGHT);
            int z = cell / HEIGHT % WIDTH;
            int y = cell % HEIGHT;
            for (var direction : directions) {
                int nextX = x + direction.getStepX();
                int nextY = y + direction.getStepY();
                int nextZ = z + direction.getStepZ();
                if (nextX < 0 || nextX >= WIDTH || nextZ < 0 || nextZ >= WIDTH
                        || nextY < 0 || nextY > surfaceLayer) continue;
                int neighbor = (nextX * WIDTH + nextZ) * HEIGHT + nextY;
                if (!cavity[neighbor] || visited[neighbor]) continue;
                visited[neighbor] = true;
                queue[reached++] = neighbor;
            }
        }
        return reached == fluidCount;
    }
}
