package com.hackerai;

import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class NetworkTrafficMonitor extends JFrame {
    private JTextField urlField;
    private JTextArea outputArea;
    private JButton resolveBtn, scanBtn, tracerouteBtn;
    private JLabel statusLabel;
    private ExecutorService executor;
    
    public NetworkTrafficMonitor() {
        executor = Executors.newSingleThreadExecutor();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("🔥 HackerAI - Network Traffic Monitor v2.0");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Panel superior
        JPanel topPanel = new JPanel(new FlowLayout());
        JLabel urlLabel = new JLabel("🎯 Target (URL/IP): ");
        urlField = new JTextField("google.com", 40);
        resolveBtn = new JButton("🔍 Resolver IP Real");
        scanBtn = new JButton("📡 Escanear Puertos + Ping");
        tracerouteBtn = new JButton("🗺️ Traceroute");
        statusLabel = new JLabel("Listo | F6 para ejecutar");
        
        topPanel.add(urlLabel);
        topPanel.add(urlField);
        topPanel.add(resolveBtn);
        topPanel.add(scanBtn);
        topPanel.add(tracerouteBtn);
        topPanel.add(statusLabel);
        
        // Área de salida
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        outputArea.setBackground(Color.BLACK);
        outputArea.setForeground(Color.GREEN);
        JScrollPane scrollPane = new JScrollPane(outputArea);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // Eventos
        resolveBtn.addActionListener(e -> resolveRealIP());
        scanBtn.addActionListener(e -> scanTarget());
        tracerouteBtn.addActionListener(e -> doTraceroute());
    }
    
    private void resolveRealIP() {
        executor.submit(() -> {
            appendOutput("\n" + "=".repeat(60) + "\n");
            appendOutput("🔍 RESOLVIENDO IP REAL: " + urlField.getText() + "\n");
            
            try {
                String host = extractHost(urlField.getText());
                InetAddress[] addresses = InetAddress.getAllByName(host);
                
                for (InetAddress addr : addresses) {
                    appendOutput("DNS Record → " + addr.getHostAddress() + 
                               " (" + addr.getHostName() + ")\n");
                }
                
                // Test conectividad
                InetAddress target = InetAddress.getByName(host);
                boolean reachable = target.isReachable(3000);
                appendOutput("📶 Ping test → " + (reachable ? "✅ ONLINE" : "❌ OFFLINE") + "\n");
                
                statusLabel.setText("Target: " + target.getHostAddress());
                
            } catch (Exception ex) {
                appendOutput("❌ Error DNS: " + ex.getMessage() + "\n");
            }
        });
    }
    
    private void scanTarget() {
        executor.submit(() -> {
            appendOutput("\n" + "=".repeat(60) + "\n");
            appendOutput("📡 ESCANEANDO: " + urlField.getText() + "\n");
            
            String target = extractHost(urlField.getText());
            
            // Ping
            runCommand("ping -n 4 " + target, "PING");
            
            // Puertos comunes
            int[] ports = {21,22,23,25,53,80,443,8080,8443,3389,5432,3306,1433};
            appendOutput("\n🔍 ESCANEANDO PUERTOS COMUNES:\n");
            
            for (int port : ports) {
                if (scanPort(target, port)) {
                    appendOutput("✅ " + port + " ABIERTO\n");
                }
            }
        });
    }
    
    private void doTraceroute() {
        executor.submit(() -> {
            appendOutput("\n" + "=".repeat(60) + "\n");
            appendOutput("🗺️ TRACEROUTE a: " + urlField.getText() + "\n");
            String target = extractHost(urlField.getText());
            runCommand("tracert -h 15 -w 1000 " + target, "TRACEROUTE");
        });
    }
    
    private boolean scanPort(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 1500);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void runCommand(String cmd, String title) {
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd.split(" "));
            pb.redirectErrorStream(true);
            Process p = pb.start();
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                appendOutput(title + ": " + line + "\n");
            }
            p.waitFor(5000, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            appendOutput(title + " ERROR: " + e.getMessage() + "\n");
        }
    }
    
    private String extractHost(String input) {
        try {
            if (input.contains("://")) {
                return new URL(input).getHost();
            }
            return input;
        } catch (Exception e) {
            return input;
        }
    }
    
    private synchronized void appendOutput(String text) {
        SwingUtilities.invokeLater(() -> {
            outputArea.append(text);
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        });
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new NetworkTrafficMonitor().setVisible(true);
        });
    }
}