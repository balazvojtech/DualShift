package utils;

import java.util.ArrayList;

import core.Config;
import ui.GamePanel;
import map.GridMap;

/**
 * Hlada cestu po mape pomocou algoritmu BFS.
 * BFS algoritmus na hladanie cesty inspirovany tutorialom - www.youtube.com/watch?v=KiCBXu4P-2Y
 */
public class Pathfinder {

    /**
     * Najde cestu medzi dvoma svetovymi poziciami.
     *
     * @param startX pociatocna suradnica X vo svete
     * @param startY pociatocna suradnica Y vo svete
     * @param targetX cielova suradnica X vo svete
     * @param targetY cielova suradnica Y vo svete
     * @param map mapa sveta
     * @param panel herny panel s aktualnou dimenziou
     * @return zoznam bodov, cez ktore sa ma entita pohybovat
     */
    public ArrayList<Vector2D> findPath(
            float startX,
            float startY,
            float targetX,
            float targetY,
            GridMap map,
            GamePanel panel
    ) {
        int startCol = this.worldToTile(startX);
        int startRow = this.worldToTile(startY);
        int targetCol = this.worldToTile(targetX);
        int targetRow = this.worldToTile(targetY);

        ArrayList<Vector2D> path = new ArrayList<>();
        if (!map.isWalkableTile(startRow, startCol, panel) || !map.isWalkableTile(targetRow, targetCol, panel)) {
            return path;
        }

        if (startRow == targetRow && startCol == targetCol) {
            path.add(this.tileCenter(targetCol, targetRow));
            return path;
        }

        int height = map.getHeight();
        int width = map.getWidth();
        boolean[][] visited = new boolean[height][width];
        int[][] previousRow = new int[height][width];
        int[][] previousCol = new int[height][width];
        ArrayList<int[]> queue = new ArrayList<>();
        int queueIndex = 0;

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                previousRow[row][col] = -1;
                previousCol[row][col] = -1;
            }
        }

        queue.add(new int[]{startRow, startCol});
        visited[startRow][startCol] = true;

        int[] rowOffsets = {-1, 1, 0, 0};
        int[] colOffsets = {0, 0, -1, 1};
        boolean found = false;
        int bestRow = startRow;
        int bestCol = startCol;
        int bestDistance = this.manhattanDistance(startRow, startCol, targetRow, targetCol);

        while (queueIndex < queue.size() && !found) {
            int[] current = queue.get(queueIndex);
            queueIndex++;
            int currentRow = current[0];
            int currentCol = current[1];

            for (int i = 0; i < rowOffsets.length; i++) {
                int nextRow = currentRow + rowOffsets[i];
                int nextCol = currentCol + colOffsets[i];

                if (!map.isWalkableTile(nextRow, nextCol, panel) || visited[nextRow][nextCol]) {
                    continue;
                }

                visited[nextRow][nextCol] = true;
                previousRow[nextRow][nextCol] = currentRow;
                previousCol[nextRow][nextCol] = currentCol;

                int currentDistance = this.manhattanDistance(nextRow, nextCol, targetRow, targetCol);
                if (currentDistance < bestDistance) {
                    bestDistance = currentDistance;
                    bestRow = nextRow;
                    bestCol = nextCol;
                }

                if (nextRow == targetRow && nextCol == targetCol) {
                    found = true;
                    break;
                }

                queue.add(new int[]{nextRow, nextCol});
            }
        }

        if (!visited[targetRow][targetCol]) {
            targetRow = bestRow;
            targetCol = bestCol;
        }

        int currentRow = targetRow;
        int currentCol = targetCol;

        while (currentRow != -1 && currentCol != -1) {
            path.addFirst(this.tileCenter(currentCol, currentRow));

            if (currentRow == startRow && currentCol == startCol) {
                break;
            }

            int nextRow = previousRow[currentRow][currentCol];
            int nextCol = previousCol[currentRow][currentCol];
            currentRow = nextRow;
            currentCol = nextCol;
        }

        return path;
    }

    /**
     * Prevedie svetovu suradnicu na index tile-u.
     *
     * @param worldCoordinate svetova suradnica na jednej osi
     * @return index tile-u v mriezke
     */
    private int worldToTile(float worldCoordinate) {
        return (int)(worldCoordinate / Config.getTileSize());
    }

    /**
     * Vypocita Manhattan vzdialenost medzi dvoma bodmi v mriezke.
     * Pouzitie Manhattan vzdialenosti inspirovane tutorialom - www.youtube.com/watch?v=gF05I8lp-WI
     *
     * @param startRow pociatocny riadok
     * @param startCol pociatocny stlpec
     * @param targetRow cielovy riadok
     * @param targetCol cielovy stlpec
     * @return vzdialenost v mriezke bez diagonal
     */
    private int manhattanDistance(int startRow, int startCol, int targetRow, int targetCol) {
        return Math.abs(targetRow - startRow) + Math.abs(targetCol - startCol);
    }

    /**
     * Vrati stred tile-u v svetovych suradniciach.
     *
     * @param col stlpec tile-u
     * @param row riadok tile-u
     * @return vektor so stredom tile-u
     */
    private Vector2D tileCenter(int col, int row) {
        float centerX = (col * Config.getTileSize()) + (Config.getTileSize() / 2.0f);
        float centerY = (row * Config.getTileSize()) + (Config.getTileSize() / 2.0f);
        return new Vector2D(centerX, centerY);
    }
}
