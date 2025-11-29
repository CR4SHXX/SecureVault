package com.securevault.service;

import com.securevault.model.PasswordEntry;
import com.securevault.exception.CustomExceptions.CSVImportException;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CSVService {
    
    public void exportToCSV(List<PasswordEntry> passwords, File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            // Header
            pw.println("site_name,email_username,password");
            
            for (PasswordEntry p : passwords) {
                pw.println(escape(p.getSiteName()) + "," + 
                          escape(p.getEmailUsername()) + "," + 
                          escape(p.getPassword()));
            }
        }
    }
    
    public List<PasswordEntry> importFromCSV(File file, int userId) throws IOException, CSVImportException {
        List<PasswordEntry> list = new ArrayList<>();
        PasswordAnalyzer analyzer = new PasswordAnalyzer();
        
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            
            while ((line = br.readLine()) != null) {
                if (firstLine && line.startsWith("site_name")) {
                    firstLine = false;
                    continue;
                }
                
                String[] parts = line.split(",");
                if (parts.length < 3) continue; // Skip invalid lines
                
                String site = parts[0].trim();
                String email = parts[1].trim();
                String pass = parts[2].trim();
                
                int strength = analyzer.calculateStrength(pass);
                
                list.add(new PasswordEntry(userId, site, email, pass, strength));
            }
        }
        
        if (list.isEmpty()) {
            throw new CSVImportException("No valid passwords found in CSV file");
        }
        
        return list;
    }
    
    private String escape(String data) {
        if (data == null) return "";
        return data.replace(",", ";"); // Simple escape for this project
    }
}
