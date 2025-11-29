package com.securevault.server;

import java.io.*;
import java.net.Socket;
import java.util.Arrays;
import java.io.File;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    
    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }
    
    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String command;
            while ((command = in.readLine()) != null) {
                System.out.println("Received: " + command);
                
                if (command.equals("PING")) {
                    out.println("PONG");
                }
                else if (command.startsWith("SAVE|")) {
                    handleSave(command, in, out);
                }
                else if (command.startsWith("RESTORE|")) {
                    handleRestore(command, out);
                }
                else if (command.startsWith("LIST_BACKUPS|")) {
                    handleListBackups(command, out);
                }
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + e.getMessage());
        }
    }
    
    private void handleSave(String command, BufferedReader in, PrintWriter out) throws IOException {
        String[] parts = command.split("\\|");
        int userId = Integer.parseInt(parts[1]);
        int nbPasswords = Integer.parseInt(parts[2]);
        
        // Ensure backup directory exists
        File backupDir = new File("backups");
        if (!backupDir.exists()) backupDir.mkdir();
        
        String filename = "backups/backup_user" + userId + "_" + System.currentTimeMillis() + ".csv";
        try (FileWriter fw = new FileWriter(filename)) {
            for (int i = 0; i < nbPasswords; i++) {
                String line = in.readLine();
                fw.write(line + "\n");
            }
        }
        
        out.println("SAVE_SUCCESS|" + filename);
    }
    
    private void handleRestore(String command, PrintWriter out) throws IOException {
        String[] parts = command.split("\\|");
        int userId = Integer.parseInt(parts[1]);
        
        File backupDir = new File("backups");
        if (!backupDir.exists()) {
            out.println("RESTORE_DATA|0");
            return;
        }
        
        File[] files = backupDir.listFiles((dir, name) -> name.startsWith("backup_user" + userId + "_"));
        if (files == null || files.length == 0) {
            out.println("RESTORE_DATA|0");
            return;
        }
        
        // Sort by name (which contains timestamp) descending
        Arrays.sort(files, (f1, f2) -> f2.getName().compareTo(f1.getName()));
        File latest = files[0];
        
        // Count lines first
        int lines = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(latest))) {
            while (reader.readLine() != null) lines++;
        }
        
        out.println("RESTORE_DATA|" + lines);
        
        try (BufferedReader reader = new BufferedReader(new FileReader(latest))) {
            String line;
            while ((line = reader.readLine()) != null) {
                out.println(line);
            }
        }
    }
    
    private void handleListBackups(String command, PrintWriter out) {
        String[] parts = command.split("\\|");
        int userId = Integer.parseInt(parts[1]);
        
        File backupDir = new File("backups");
        StringBuilder response = new StringBuilder("BACKUP_LIST");
        
        if (backupDir.exists()) {
            File[] files = backupDir.listFiles((dir, name) -> name.startsWith("backup_user" + userId + "_"));
            if (files != null) {
                for (File f : files) {
                    response.append("|").append(f.getName());
                }
            }
        }
        out.println(response.toString());
    }
}
