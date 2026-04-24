package com.game.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;

public abstract class Fish {
    protected double x;
    protected double y;
    protected double width;
    protected double height;
    protected double speed;
    protected double direction; // 1 for right, -1 for left
    protected Color bodyColor;
    protected Color tailColor;
    protected int sizeLevel;

    public Fish(double x, double y, int sizeLevel) {
        this.x = x;
        this.y = y;
        this.sizeLevel = sizeLevel;
        this.initSizeByLevel();
        this.initRandomColors();
    }

    protected void initSizeByLevel() {
        switch (sizeLevel) {
            case 0:
                this.width = 22;
                this.height = 15;
                this.speed = 3.0;
                break;
            case 1:
                this.width = 30;
                this.height = 20;
                this.speed = 2.5;
                break;
            case 2:
                this.width = 40;
                this.height = 25;
                this.speed = 2.2;
                break;
            case 3:
                this.width = 50;
                this.height = 30;
                this.speed = 2.0;
                break;
            case 4:
                this.width = 65;
                this.height = 40;
                this.speed = 1.8;
                break;
            case 5:
                this.width = 80;
                this.height = 50;
                this.speed = 1.6;
                break;
            case 6:
                this.width = 100;
                this.height = 60;
                this.speed = 1.4;
                break;
            case 7:
                this.width = 120;
                this.height = 70;
                this.speed = 1.2;
                break;
            case 8:
                this.width = 140;
                this.height = 80;
                this.speed = 1.0;
                break;
            default:
                this.width = 30;
                this.height = 20;
                this.speed = 2.5;
                break;
        }
    }

    protected void initRandomColors() {
        int r = (int) (Math.random() * 150) + 100;
        int g = (int) (Math.random() * 150) + 50;
        int b = (int) (Math.random() * 150) + 50;
        this.bodyColor = new Color(r, g, b);
        this.tailColor = this.bodyColor.darker();
    }

    public abstract void move(int panelWidth, int panelHeight);

    public void draw(Graphics2D g2d) {
        g2d.setColor(bodyColor);
        Ellipse2D.Double body = new Ellipse2D.Double(x, y, width * 0.7, height);
        g2d.fill(body);

        g2d.setColor(tailColor);
        int tailWidth = (int) (width * 0.35);
        int tailHeight = (int) (height * 0.8);
        int tailX = (int) (direction > 0 ? x - tailWidth + 5 : x + width * 0.65 - 5);
        int tailY = (int) (y + height * 0.1);
        int[] tailXPoints = {
                tailX,
                tailX + tailWidth,
                tailX + tailWidth
        };
        int[] tailYPoints = {
                tailY + tailHeight / 2,
                tailY,
                tailY + tailHeight
        };
        g2d.fillPolygon(tailXPoints, tailYPoints, 3);

        g2d.setColor(Color.WHITE);
        double eyeRadius = width * 0.08;
        double eyeX = direction > 0 ? x + width * 0.55 : x + width * 0.15;
        double eyeY = y + height * 0.25;
        g2d.fillOval((int) eyeX, (int) eyeY, (int) eyeRadius * 2, (int) eyeRadius * 2);

        g2d.setColor(Color.BLACK);
        double pupilRadius = eyeRadius * 0.6;
        double pupilX = direction > 0 ? eyeX + eyeRadius * 0.5 : eyeX + eyeRadius * 0.1;
        g2d.fillOval((int) pupilX, (int) (eyeY + eyeRadius * 0.3), (int) pupilRadius * 2, (int) pupilRadius * 2);

        g2d.setColor(bodyColor.darker());
        g2d.setStroke(new java.awt.BasicStroke(1));
        g2d.draw(body);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, (int) width, (int) height);
    }

    public boolean collidesWith(Fish other) {
        return this.getBounds().intersects(other.getBounds());
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getDirection() {
        return direction;
    }

    public void setDirection(double direction) {
        this.direction = direction;
    }

    public Color getBodyColor() {
        return bodyColor;
    }

    public void setBodyColor(Color bodyColor) {
        this.bodyColor = bodyColor;
    }

    public Color getTailColor() {
        return tailColor;
    }

    public void setTailColor(Color tailColor) {
        this.tailColor = tailColor;
    }

    public int getSizeLevel() {
        return sizeLevel;
    }

    public void setSizeLevel(int sizeLevel) {
        this.sizeLevel = sizeLevel;
        this.initSizeByLevel();
    }
}
