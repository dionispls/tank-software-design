package ru.mipt.bit.platformer.level;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.objects.TankObject;
import ru.mipt.bit.platformer.objects.TreeObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LevelLoader {

    public static class LevelData {
        public final TankObject player;
        public final List<TreeObject> trees;

        public LevelData(TankObject player, List<TreeObject> trees) {
            this.player = player;
            this.trees = trees;
        }
    }

    public static LevelData loadFromTextFile(String path, float movementSpeed) {
        List<TreeObject> trees = new ArrayList<>();
        TankObject player = null;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(LevelLoader.class.getClassLoader().getResourceAsStream(path)))) {

            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }

            int height = lines.size();
            int width = lines.get(0).length();

            int y = 0;
            for (int row = lines.size() - 1; row >= 0; row--) {
                String current = lines.get(row);
                for (int x = 0; x < current.length(); x++) {
                    char c = current.charAt(x);
                    switch (c) {
                        case 'T':
                            trees.add(new TreeObject(new GridPoint2(x, y)));
                            break;
                        case 'X':
                            player = new TankObject(new GridPoint2(x, y), movementSpeed);
                            break;
                        default:
                            break;
                    }
                }
                y++;
            }

        } catch (IOException | NullPointerException e) {
            throw new RuntimeException(e);
        }
        return new LevelData(player, trees);
    }

    public static LevelData generateRandom(int width, int height, int treeCount, float movementSpeed) {
        Random random = new Random();
        List<TreeObject> trees = new ArrayList<>();
        boolean[][] occupied = new boolean[width][height];

        for (int i = 0; i < treeCount; i++) {
            int x, y;
            do {
                x = random.nextInt(width);
                y = random.nextInt(height - 2);
            } while (occupied[x][y]);
            occupied[x][y] = true;
            trees.add(new TreeObject(new GridPoint2(x, y)));
        }


        int startX = width / 2;
        int startY = height / 2;

        while (occupied[startX][startY]) {
            if (++startX >= width) {
                startX = 0;
                if (++startY >= height) startY = 0;
            }
        }
        GridPoint2 playerPos = new GridPoint2(startX, startY);
        occupied[startX][startY] = true;

        TankObject player = new TankObject(playerPos, movementSpeed);

        return new LevelData(player, trees);
    }
}
