package model;

public class Maze {
    private final TileType[][] tiles;
    private final int rows;
    private final int cols;
    private int pelletsRemaining;

    // Beispiel-Layout (kannst du später beliebig erweitern)
    // # = Wand, . = Punkt, o = Power-Pellet, - = Geister-Tür, ' ' = leer
    private static final String[] DEFAULT_LAYOUT = {
            "###################",
            "#o.......#.......o#",
            "#.##.###.#.###.##.#",
            "#.................#",
            "#.##.#.#####.#.##.#",
            "#....#...#...#....#",
            "####.### # ###.####",
            "   #.#       #.#   ",
            "####.# ##-## #.####",
            "       #   #       ",
            "####.# ##### #.####",
            "   #.#       #.#   ",
            "####.# ##### #.####",
            "#........#........#",
            "#.##.###.#.###.##.#",
            "#o.#..... .....#.o#",
            "##.#.#.#####.#.#.##",
            "#....#...#...#....#",
            "#.######.#.######.#",
            "#.................#",
            "###################"
    };

    public Maze() {
        this(DEFAULT_LAYOUT);
    }

    public Maze(String[] layout) {
        this.rows = layout.length;
        this.cols = layout[0].length();
        this.tiles = new TileType[rows][cols];
        this.pelletsRemaining = 0;
        parseLayout(layout);
    }

    private void parseLayout(String[] layout) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char ch = layout[r].charAt(c);
                tiles[r][c] = switch (ch) {
                    case '#' -> TileType.WALL;
                    case '.' -> {
                        pelletsRemaining++;
                        yield TileType.PELLET;
                    }
                    case 'o' -> {
                        pelletsRemaining++;
                        yield TileType.POWER_PELLET;
                    }
                    case '-' -> TileType.GHOST_HOUSE_DOOR;
                    default -> TileType.EMPTY;
                };
            }
        }
    }

    public boolean isWall(int col, int row) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return false; // Ermöglicht Tunnel links/rechts (Wrapping)
        }
        return tiles[row][col] == TileType.WALL;
    }

    public TileType getTile(int col, int row) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return TileType.EMPTY;
        }
        return tiles[row][col];
    }

    public void clearTile(int col, int row) {
        TileType current = getTile(col, row);
        if (current == TileType.PELLET || current == TileType.POWER_PELLET) {
            tiles[row][col] = TileType.EMPTY;
            pelletsRemaining--;
        }
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getPelletsRemaining() { return pelletsRemaining; }
}