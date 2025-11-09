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
        public final List<TankObject> aiTanks;
        public final List<TreeObject> trees;
        public final int width;
        public final int height;

        public LevelData(TankObject player, List<TankObject> aiTanks, List<TreeObject> trees, int width, int height) {
            this.player = player;
            this.aiTanks = aiTanks;
            this.trees = trees;
            this.width = width;
            this.height = height;
        }
    }

    public static LevelData loadFromTextFile(String path, float movementSpeed, int aiTankCount) {
        List<TreeObject> trees = new ArrayList<>();
        List<TankObject> aiTanks = new ArrayList<>();
        TankObject player = null;
        int width = 0;
        int height = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(LevelLoader.class.getClassLoader().getResourceAsStream(path)))) {

            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }

            height = lines.size();
            width = lines.get(0).length();
            boolean[][] occupied = new boolean[width][height];

            int y = 0;
            for (int row = lines.size() - 1; row >= 0; row--) {
                String current = lines.get(row);
                for (int x = 0; x < current.length(); x++) {
                    char c = current.charAt(x);
                    switch (c) {
                        case 'T':
                            trees.add(new TreeObject(new GridPoint2(x, y)));
                            occupied[x][y] = true;
                            break;
                        case 'X':
                            player = new TankObject(new GridPoint2(x, y), movementSpeed);
                            occupied[x][y] = true;
                            break;
                        default:
                            break;
                    }
                }
                y++;
            }

            Random random = new Random();
            for (int i = 0; i < aiTankCount; i++) {
                int x, yPos;
                int attempts = 0;
                do {
                    x = random.nextInt(width);
                    yPos = random.nextInt(height);
                    attempts++;
                    if (attempts > width * height * 2) break;
                } while (occupied[x][yPos]);
                
                if (!occupied[x][yPos]) {
                    occupied[x][yPos] = true;
                    aiTanks.add(new TankObject(new GridPoint2(x, yPos), movementSpeed));
                }
            }

        } catch (IOException | NullPointerException e) {
            throw new RuntimeException(e);
        }
        return new LevelData(player, aiTanks, trees, width, height);
    }

    public static LevelData generateRandom(int width, int height, int treeCount, 
                                          float movementSpeed, int aiTankCount) {
        Random random = new Random();
        List<TreeObject> trees = new ArrayList<>();
        List<TankObject> aiTanks = new ArrayList<>();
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

        for (int i = 0; i < aiTankCount; i++) {
            int x, y;
            int attempts = 0;
            do {
                x = random.nextInt(width);
                y = random.nextInt(height);
                attempts++;
                if (attempts > width * height * 2) break;
            } while (occupied[x][y]);
            
            if (!occupied[x][y]) {
                occupied[x][y] = true;
                aiTanks.add(new TankObject(new GridPoint2(x, y), movementSpeed));
            }
        }

        return new LevelData(player, aiTanks, trees, width, height);
    }
}
