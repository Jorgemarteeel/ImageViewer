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

    public static Desktop create(SwingImageDisplay imageDisplay) throws IOException {
        return new Desktop(imageDisplay);
    }

    private Desktop(SwingImageDisplay imageDisplay) {
        this.commands = new HashMap<>();
        this.setTitle("Image Viewer");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(800, 600);
        this.setLayout(new BorderLayout());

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

        imageDisplay.setBounds(0, 0, 800, 600);
        layeredPane.add(imageDisplay, JLayeredPane.DEFAULT_LAYER);

        JPanel zoomPanel = zoomPanel();
        zoomPanel.setBounds(700, 20, 80, 90);
        layeredPane.add(zoomPanel, JLayeredPane.PALETTE_LAYER);

        layeredPane.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                imageDisplay.setBounds(0, 0, layeredPane.getWidth(), layeredPane.getHeight());
                zoomPanel.setLocation(layeredPane.getWidth() - 90, 20);
            }
        });

        return layeredPane;
    }

    private JPanel zoomPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
        panel.setOpaque(false);
        panel.add(button("zoom_in"));
        panel.add(button("zoom_out"));
        return panel;
    }

    private JPanel toolbar() {
        JPanel panel = new JPanel(new FlowLayout(CENTER));
        panel.add(button("prev"));
        panel.add(button("next"));
        return panel;
    }

    private JButton button(String name) {
        String label = switch (name) {
            case "prev" -> "<";
            case "next" -> ">";
            case "zoom_in" -> "+";
            case "zoom_out" -> "-";
            default -> name;
        };
        JButton button = new JButton(label);
        button.addActionListener(e -> commands.get(name).execute());
        return button;
    }

    public Desktop put(String name, Command command) {
        commands.put(name, command);
        return this;
    }
}
