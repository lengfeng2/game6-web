package com.game.entity;

import java.util.Random;

public class EnemyFish extends Fish {
    private static final Random random = new Random();
    private double rotationAngle;
    private double rotationSpeed;

    public EnemyFish(double x, double y, int sizeLevel, boolean fromLeft) {
        super(x, y, sizeLevel);
        this.direction = fromLeft ? 1 : -1;
        this.rotationAngle = random.nextDouble() * Math.PI * 2;
        this.rotationSpeed = (random.nextDouble() - 0.5) * 0.05;
    }

    @Override
    public void move(int panelWidth, int panelHeight) {
        x += direction * speed;

        rotationAngle += rotationSpeed;
        double yOffset = Math.sin(rotationAngle) * 0.5;
        y += yOffset;

        if (y < 20) y = 20;
        if (y > panelHeight - height - 20) y = panelHeight - height - 20;
    }

    public boolean isOutOfScreen(int panelWidth, int panelHeight) {
        if (direction > 0) {
            return x > panelWidth + width;
        } else {
            return x < -width;
        }
    }

    public static EnemyFish spawnEnemy(int panelWidth, int panelHeight, int playerSizeLevel) {
        int enemySizeLevel = generateEnemySizeLevel(playerSizeLevel);

        boolean fromLeft = random.nextBoolean();
        double x = fromLeft ? -80 : panelWidth + 80;
        double y = random.nextInt(panelHeight - 100) + 50;

        return new EnemyFish(x, y, enemySizeLevel, fromLeft);
    }

    private static int generateEnemySizeLevel(int playerSizeLevel) {
        int[] possibleLevels;

        if (playerSizeLevel == 1) {
            possibleLevels = new int[]{0, 0, 1, 1, 2};
        } else if (playerSizeLevel == 2) {
            possibleLevels = new int[]{0, 1, 1, 2, 2, 3};
        } else if (playerSizeLevel == 3) {
            possibleLevels = new int[]{1, 2, 2, 3, 3, 4};
        } else if (playerSizeLevel == 4) {
            possibleLevels = new int[]{2, 3, 3, 4, 4, 5};
        } else if (playerSizeLevel == 5) {
            possibleLevels = new int[]{3, 4, 4, 5, 5, 6};
        } else if (playerSizeLevel == 6) {
            possibleLevels = new int[]{4, 5, 5, 6, 6, 7};
        } else if (playerSizeLevel == 7) {
            possibleLevels = new int[]{5, 6, 6, 7, 7, 8};
        } else {
            possibleLevels = new int[]{6, 7, 7, 8, 8, 8};
        }

        int count = possibleLevels.length;
        int[] weights = new int[count];
        for (int i = 0; i < count; i++) {
            int level = possibleLevels[i];
            int diff = Math.abs(level - playerSizeLevel);
            weights[i] = Math.max(1, 10 - diff * 2);
        }

        int totalWeight = 0;
        for (int w : weights) {
            totalWeight += w;
        }

        int randomValue = random.nextInt(totalWeight);
        int cumulativeWeight = 0;
        for (int i = 0; i < count; i++) {
            cumulativeWeight += weights[i];
            if (randomValue < cumulativeWeight) {
                return possibleLevels[i];
            }
        }

        return possibleLevels[count / 2];
    }
}
