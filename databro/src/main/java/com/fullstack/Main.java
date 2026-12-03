package com.fullstack;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.fullstack.db.DBConnector;
//name
//price
public class Main {
    
    
    static Connection connection = null;
    static Scanner scan = null;

    public static void printData() {
        try {
        connection = DBConnector.dbConnection();

            scan = new Scanner(System.in);
            var state = connection.prepareStatement("SELECT * FROM wraps");
            var result = state.executeQuery();
            System.out.println("""
            | ID |  Nombre | Precio |
            -------------------------------
            """);
            while(result.next()){
                var wrapId = result.getString("id");
                var wrapName = result.getString("name");
                var theprice = result.getString("price");
                System.out.println(String.format("""
                |%s    |%s   |%s     |
                """,wrapId,wrapName, theprice)); 
            }
        } catch (Exception e) {
            throw new RuntimeException("Error connecting to the database", e);
        }
    }

    public static boolean isAValidNumber(String value) {
        try {
            var val = Integer.parseInt(value);
            if (val < 0) {
                throw new NumberFormatException();
            }
            return true;
        } catch (NumberFormatException e) {
            System.out.println("Debes ingresar un número entero válido.");
            return false;
        }
    }

    public static void updateRegister() throws SQLException {
        try {
            scan = new Scanner(System.in);
            connection = DBConnector.dbConnection();
            System.out.println("LOS REGISTROS EXISTENTES SON: ");
            printData();
            System.out.println("");
            System.out.print("Ingrese el ID del registro a editar: ");

            var idToUpdate = scan.nextLine();

            if (!isAValidNumber(idToUpdate)) return;
            var  singleIdState = connection.prepareStatement("SELECT * FROM wraps WHERE id = ?");
            singleIdState.setString(1, idToUpdate);
            var singleIdRes = singleIdState.executeQuery();
            System.out.println("""
            Registro a editar|
            ------------------
            Nombre   | Precio
            ------------------------
            """);
            while (singleIdRes.next()) {
                System.out.print(String.format("""
                |%s    |  %s |
                
                """, singleIdRes.getString("name"), singleIdRes.getString("price")));
            }
            System.out.println(" ");
            System.out.print("Nombre nuevo: ");
            var newName = scan.nextLine();
            System.out.print("Precio nuevo: ");
            var newPrice = scan.nextLine();
            if (newName.trim().isEmpty() && newPrice.trim().isEmpty()) {
                System.out.println("No hay cambios por realizar. Actualización cancelada");
                return;
            }

            var updateStat = connection.prepareStatement("UPDATE wraps SET name = ?, price = ? WHERE id = ?");
            updateStat.setString(1, newName);
            updateStat.setString(2, newPrice);
            updateStat.setString(3, idToUpdate);
            var updateRes = updateStat.executeUpdate();
            if (updateRes == 1) {
                System.out.println("Registro " + idToUpdate+" actualizado exitósamente");
            }  else {
                System.out.println("CAGASTE BRO");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error connecting to the database", e);
        }
    }

    public static void deleteRegister() throws SQLException{
        List<String> ids = new ArrayList<>();
        try {
            connection = DBConnector.dbConnection();
            scan = new Scanner(System.in);

            var listStat = connection.prepareStatement("SELECT id from wraps");
            var listResult = listStat.executeQuery();
            while(listResult.next()) {
                ids.add(listResult.getString("id"));
            }
            System.out.println("IDs registrados" + ids.toString());

                System.out.print("Indica el ID a elimina: ");
                String toDelete = scan.nextLine();
                if (Integer.parseInt(toDelete) < 0 || !ids.contains(toDelete)) {
                    System.out.println("EL ID NO EXISTE O NO ES UN VALOR VÁLIDO");
                    return; 
                } 
            
            var deleteStat = connection.prepareStatement("DELETE FROM wraps where id = ?");
            deleteStat.setInt(1, Integer.parseInt(toDelete));
            var done = deleteStat.executeUpdate();
            if (done == 1 ){
                System.out.println("REGISTRO " + toDelete + " ELIMINADO EXITÓSAMENTE");
            } else {
                System.out.println("NO SE PUDO ELIMINAR EL REGISTRO " + toDelete);
            }
        } catch (NumberFormatException e) {
            System.out.println("Debes ingresar un número entero válido.");
            return;
        } 
        catch (Exception e) {
            throw new RuntimeException("Error connecting to the database", e);
        }
    }

    public static void addRegister() throws SQLException {
        try {
        connection = DBConnector.dbConnection();

            scan = new Scanner(System.in);

            var stmt = connection.prepareStatement("INSERT INTO wraps (name, price) VALUES (?, ?)");
            System.out.print("Nombre de nuevo wrap: ");
            var wrapname = scan.nextLine(); 
            System.out.print("Precio de nuevo wrap: ");
            var wrapprice = scan.nextDouble();
            stmt.setString(1, wrapname);
            stmt.setDouble(2, wrapprice);
            var done = stmt.executeUpdate();
            if (done == 1) {
                System.out.println("Registro creado exitosamente");
            } else {
                System.out.println("No se pudo crear el registro");
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error connecting to the database", e);
        }

    }

    public static void main(String[] args) throws SQLException {
        scan = new Scanner(System.in);
        
        
        for(;;) {
            System.out.println("""
            Seleccione una de las opciones
            1 -> Ver datos de la DB
            2 -> Agregar un registro nuevo
            3 -> Editar un registro
            4 -> Eliminar un registro
            5 -> Terminar simulación
            ------------------------------------------------    
            """
            );
            System.out.print("Opción: ");
            var option = scan.nextInt();
            if (option == 5) {
                System.out.println("Fin de la simulación");
                break;
            }

            switch (option) {
                case 1:
                    printData();
                    break;
                case 2:
                    addRegister();
                break;
                case 3:
                    updateRegister();
                    break;
                case 4:
                    deleteRegister();
                    break;
                default:
                    System.out.println("No es una opción válida, vuelva a intentarlo");
                    break;
                }
        }

    }
}