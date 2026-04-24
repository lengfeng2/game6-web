package com.game.entity;

import java.awt.Color;

public class PlayerFish extends Fish {
    private int score;
    private int lives;
    private int eatCount;
    private boolean isInvincible;
    private int invincibleTimer;
    private double targetX;
    private double targetY;

    public PlayerFish(double x, double y) {
        super(x, y, 1);
        this.score = 0;
        this.lives = 3;
        this.eatCount = 0;
        this.isInvincible = false;
        this.invincibleTimer = 0;
        this.direction = 1;
        this.bodyColor = new Color(255, 215, 0);
        this.tailColor = new Color(255, 165, 0);
        this.targetX = x;
        this.targetY = y;
    }

    @Override
    public void move(int panelWidth, int panelHeight) {
        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > 2) {
            double moveX = (dx / distance) * speed;
            double moveY = (dy / distance) * speed;
            x += moveX;
            y += moveY;

            if (dx > 0) {
                direction = 1;
            } else if (dx < 0) {
                direction = -1;
            }
        }

        if (x < 0) x = 0;
        if (x > panelWidth - width) x = panelWidth - width;
        if (y < 0) y = 0;
        if (y > panelHeight - height) y = panelHeight - height;

        if (isInvincible) {
            invincibleTimer--;
            if (invincibleTimer <= 0) {
                isInvincible = false;
            }
        }
    }

    public void moveTo(double targetX, double targetY) {
        this.targetX = targetX - width / 2;
        this.targetY = targetY - height / 2;
    }

    public void eatFish(EnemyFish fish) {
        int sizeDifference = this.sizeLevel - fish.getSizeLevel();
        int pointsGained = sizeDifference * 10 + fish.getSizeLevel() * 5;
        score += pointsGained;
        eatCount++;

        int fishNeeded = 3 + sizeLevel;
        if (eatCount >= fishNeeded) {
            grow();
            eatCount = 0;
        }
    }

    private void grow() {
        if (sizeLevel < 8) {
            sizeLevel++;
            initSizeByLevel();
        }
    }

    public boolean canEat(EnemyFish fish) {
        return this.sizeLevel > fish.getSizeLevel();
    }

    public boolean isDanger(EnemyFish fish) {
        return fish.getSizeLevel() > this.sizeLevel;
    }

    public void takeDamage() {
        if (!isInvincible) {
            lives--;
            isInvincible = true;
            invincibleTimer = 120;
        }
    }

    public boolean isInvincible() {
        return isInvincible;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public int getEatCount() {
        return eatCount;
    }

    public void setEatCount(int eatCount) {
        this.eatCount = eatCount;
    }

    public double getTargetX() {
        return targetX;
    }

    public void setTargetX(double targetX) {
        this.targetX = targetX;
    }

    public double getTargetY() {
        return targetY;
    }

    public void setTargetY(double targetY) {
        this.targetY = targetY;
    }
}
