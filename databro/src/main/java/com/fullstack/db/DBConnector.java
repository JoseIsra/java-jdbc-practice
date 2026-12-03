package com.fullstack.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnector {
  private final static String URL = "jdbc:mysql://localhost:3306/javaventure";
  private final static String USER = "root";
  private final static String PASSWORD = "root";

  public static Connection dbConnection() throws SQLException{
    try {
    return DriverManager.getConnection(URL, USER, PASSWORD);
    } catch (SQLException e) {
      System.out.println("Sucedió un problema al conectarse a la DB" + e);
      throw e;
    } 
  }
}
