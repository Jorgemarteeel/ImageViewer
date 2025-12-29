package software.ulpgc.imageviewer.application.gui;

import software.ulpgc.imageviewer.architecture.command.Command;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static java.awt.BorderLayout.SOUTH;
import static java.awt.FlowLayout.CENTER;

public class Desktop extends JFrame {

    private final Map<String, Command> commands;

    private static final Color BACKGROUND = new Color(30, 30, 30);
    private static final Color TOOLBAR = new Color(43, 43, 43);
    private static final Color BUTTON = new Color(60, 60, 60);
    private static final Color TEXT = Color.WHITE;

    public static Desktop create(SwingImageDisplay imageDisplay) throws IOException {
        return new Desktop(imageDisplay);
    }

    private Desktop(SwingImageDisplay imageDisplay) {
        this.commands = new HashMap<>();

        this.setTitle("Image Viewer");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(900, 650);
        this.setLayout(new BorderLayout());
        this.getContentPane().setBackground(BACKGROUND);

        this.getContentPane().add(layeredView(imageDisplay), BorderLayout.CENTER);
        this.getContentPane().add(toolbar(), SOUTH);

        this.setLocationRelativeTo(null);

        this.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT -> commands.get("prev").execute();
                    case KeyEvent.VK_RIGHT -> commands.get("next").execute();
                }
            }
        });

        this.setFocusable(true);
    }

    private JLayeredPane layeredView(SwingImageDisplay imageDisplay) {
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setLayout(null);
        layeredPane.setBackground(BACKGROUND);
        layeredPane.setOpaque(true);

        imageDisplay.setBounds(0, 0, 900, 650);
        layeredPane.add(imageDisplay, JLayeredPane.DEFAULT_LAYER);

        JPanel zoomPanel = zoomPanel();
        zoomPanel.setBounds(820, 20, 48, 96);
        layeredPane.add(zoomPanel, JLayeredPane.PALETTE_LAYER);

        layeredPane.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                imageDisplay.setBounds(0, 0, layeredPane.getWidth(), layeredPane.getHeight());
                zoomPanel.setLocation(layeredPane.getWidth() - 60, 20);
            }
        });

        return layeredPane;
    }

    private JPanel zoomPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 8, 8));
        panel.setOpaque(false);
        panel.add(overlayButton("+", "zoom_in"));
        panel.add(overlayButton("−", "zoom_out"));
        return panel;
    }

    private JButton overlayButton(String label, String command) {
        JButton button = new JButton(label);
        button.setFont(new Font("SansSerif", Font.BOLD, 18));
        button.setForeground(TEXT);
        button.setBackground(new Color(0, 0, 0, 140));
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> commands.get(command).execute());
        return button;
    }

    private JPanel toolbar() {
        JPanel panel = new JPanel(new FlowLayout(CENTER, 20, 12));
        panel.setBackground(TOOLBAR);

        panel.add(toolbarButton("<", "prev"));
        panel.add(toolbarButton(">", "next"));

        return panel;
    }

    private JButton toolbarButton(String label, String command) {
        JButton button = new JButton(label);
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.setForeground(TEXT);
        button.setBackground(BUTTON);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> commands.get(command).execute());
        return button;
    }

    public Desktop put(String name, Command command) {
        commands.put(name, command);
        return this;
    }
}
