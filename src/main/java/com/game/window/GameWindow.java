package com.game.window;

import com.game.constant.GameState;
import com.game.panel.GamePanel;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameWindow extends JFrame {
    private GamePanel gamePanel;

    public GameWindow() {
        setTitle("大鱼吃小鱼 - 海底大冒险");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        gamePanel = new GamePanel();
        add(gamePanel);

        pack();
        setLocationRelativeTo(null);

        addMouseListeners();
    }

    private void addMouseListeners() {
        gamePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                GameState state = gamePanel.getGameState();
                if (state == GameState.START) {
                    gamePanel.startGame();
                } else if (state == GameState.GAME_OVER) {
                    gamePanel.restartGame();
                }
            }
        });
    }

    public void showWindow() {
        setVisible(true);
        gamePanel.requestFocusInWindow();
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }
}
