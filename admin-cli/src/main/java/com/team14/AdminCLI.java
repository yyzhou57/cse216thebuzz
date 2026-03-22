package com.team14;

import java.sql.*;
import java.util.Properties;
import java.util.Scanner;
/**
 * AdminCLI is a terminal-based Java program that allows an administrator
 * to manage a PostgreSQL 'ideas' table. It supports table creation, deletion,
 * and message operations (insert, update, delete, view). It connects to
 * the backend database using JDBC and reads credentials from a properties file.
 */

public class AdminCLI {
    private static final String CREATE_TABLE_SQL =
        "CREATE TABLE IF NOT EXISTS ideas (" +
        "id SERIAL PRIMARY KEY, " +
        "idea TEXT CHECK (char_length(idea) <= 512), " +
        "likes INTEGER DEFAULT 0);";

    private static final String DROP_TABLE_SQL = "DROP TABLE IF EXISTS ideas;";
    private static final String DELETE_IDEA_SQL = "DELETE FROM ideas WHERE id = ?;";
    private static final String INSERT_IDEA_SQL = "INSERT INTO ideas (idea, likes) VALUES (?, ?);";
    private static final String UPDATE_IDEA_SQL = "UPDATE ideas SET idea = ?, likes = ? WHERE id = ?;";
    private static final String SELECT_ALL_SQL = "SELECT * FROM ideas;";
    private static final String SELECT_ID_SQL = "SELECT * FROM ideas WHERE id = ?;";

    private static Connection connect() throws Exception {
        Properties props = new Properties();
        props.load(AdminCLI.class.getClassLoader().getResourceAsStream("db.properties"));
        return DriverManager.getConnection(props.getProperty("url"), props);
    }

    public static void createTable() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(CREATE_TABLE_SQL);
            System.out.println("✅ Table 'ideas' created or already exists.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void dropTable() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(DROP_TABLE_SQL);
            System.out.println("🗑️ Table 'ideas' dropped.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void insertIdea(String idea, int likes) {
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(INSERT_IDEA_SQL)) {
            stmt.setString(1, idea);
            stmt.setInt(2, likes);
            stmt.executeUpdate();
            System.out.println("✅ New idea inserted.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showAllIdeas() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(SELECT_ALL_SQL);
            System.out.println("\n📋 Existing Ideas:");
            while (rs.next()) {
                System.out.printf("ID: %d | Idea: %s | Likes: %d\n",
                        rs.getInt("id"), rs.getString("idea"), rs.getInt("likes"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean ideaExists(int id) {
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(SELECT_ID_SQL)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void updateIdea(int id, String newIdea, int newLikes) {
        if (!ideaExists(id)) {
            System.out.println("❌ Idea with ID " + id + " does not exist.");
            return;
        }
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(UPDATE_IDEA_SQL)) {
            stmt.setString(1, newIdea);
            stmt.setInt(2, newLikes);
            stmt.setInt(3, id);
            stmt.executeUpdate();
            System.out.println("✅ Idea updated.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteIdea(int id) {
        if (!ideaExists(id)) {
            System.out.println("❌ Idea with ID " + id + " does not exist.");
            return;
        }
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(DELETE_IDEA_SQL)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("🗑️ Idea deleted.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int option = -1;
    
        System.out.println("📋 Welcome to the Admin CLI!");
    
        while (option != 0) {
            System.out.println("\nChoose an option:");
            System.out.println("[1] Create table");
            System.out.println("[2] Drop table");
            System.out.println("[3] Insert new idea");
            System.out.println("[4] View all ideas");
            System.out.println("[5] Update existing idea");
            System.out.println("[6] Delete idea");
            System.out.println("[0] Exit");
            System.out.print("Enter option: ");
    
            if (!scanner.hasNextInt()) {
                System.out.println("❌ Please enter a valid number.");
                scanner.next(); // Clear invalid input
                continue;
            }
    
            option = scanner.nextInt();
            scanner.nextLine(); // consume newline
    
            switch (option) {
                case 1:
                    createTable();
                    break;
                case 2:
                    dropTable();
                    break;
                case 3:
                    System.out.print("Enter idea message: ");
                    String idea = scanner.nextLine();
                    System.out.print("Enter like count: ");
                    int likes = scanner.nextInt();
                    scanner.nextLine(); // consume newline
                    insertIdea(idea, likes);
                    break;
                case 4:
                    showAllIdeas();
                    break;
                case 5:
                    showAllIdeas();
                    System.out.print("Enter ID to update: ");
                    int updateId = scanner.nextInt();
                    scanner.nextLine(); // consume newline
                    System.out.print("Enter new message: ");
                    String newMsg = scanner.nextLine();
                    System.out.print("Enter new like count: ");
                    int newLikes = scanner.nextInt();
                    scanner.nextLine(); // consume newline
                    updateIdea(updateId, newMsg, newLikes);
                    break;
                case 6:
                    showAllIdeas();
                    System.out.print("Enter ID to delete: ");
                    int deleteId = scanner.nextInt();
                    scanner.nextLine(); // consume newline
                    deleteIdea(deleteId);
                    break;
                case 0:
                    System.out.println("👋 Exiting Admin CLI.");
                    break;
                default:
                    System.out.println("❌ Invalid option.");
            }
        }
    
        scanner.close();
    }
}