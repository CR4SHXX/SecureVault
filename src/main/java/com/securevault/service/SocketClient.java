package com.securevault.service;

import com.securevault.model.PasswordEntry;
import com.securevault.exception.CustomExceptions.SocketConnectionException;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class SocketClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    
    public void connect(String host, int port) throws SocketConnectionException {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) {
            throw new SocketConnectionException("Could not connect to server: " + e.getMessage());
        }
    }
    
    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public boolean isConnected() {
        return socket != null && !socket.isClosed() && socket.isConnected();
    }
    
    public long ping() throws IOException {
        long start = System.currentTimeMillis();
        out.println("PING");
        String response = in.readLine();
        if ("PONG".equals(response)) {
            return System.currentTimeMillis() - start;
        }
        throw new IOException("Invalid response from server");
    }
    
    public String saveToServer(int userId, List<PasswordEntry> passwords) throws IOException {
        out.println("SAVE|" + userId + "|" + passwords.size());
        
        for (PasswordEntry pwd : passwords) {
            String line = pwd.getEntryId() + "," + 
                         pwd.getSiteName() + "," + 
                         pwd.getEmailUsername() + "," + 
                         pwd.getPassword() + "," + 
                         pwd.getStrengthScore();
            out.println(line);
        }
        
        String response = in.readLine(); // Expecting SAVE_SUCCESS|filename
        return response;
    }
    
    public List<PasswordEntry> restoreFromServer(int userId) throws IOException {
        out.println("RESTORE|" + userId + "|latest");
        
        String firstLine = in.readLine();
        List<PasswordEntry> list = new ArrayList<>();
        
        if (firstLine != null && firstLine.startsWith("RESTORE_DATA")) {
            int nbLines = Integer.parseInt(firstLine.split("\\|")[1]);
            
            for (int i = 0; i < nbLines; i++) {
                String line = in.readLine();
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    // entry_id, site, email, pass, score
                    list.add(new PasswordEntry(
                        0, // ID will be generated on insert
                        userId,
                        parts[1],
                        parts[2],
                        parts[3],
                        Integer.parseInt(parts[4])
                    ));
                }
            }
        }
        return list;
    }
    
    public List<String> listBackups(int userId) throws IOException {
        out.println("LIST_BACKUPS|" + userId);
        String response = in.readLine();
        List<String> backups = new ArrayList<>();
        
        if (response != null && response.startsWith("BACKUP_LIST")) {
            String[] parts = response.split("\\|");
            for (int i = 1; i < parts.length; i++) {
                backups.add(parts[i]);
            }
        }
        return backups;
    }
}
