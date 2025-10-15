/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Conexion;

/**
 *
 * @author CESAR
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
public final class Conexion {
    private final String url;
    private final String driver;
    private final String user;
    private final String pass;
    private final String bd;
    Connection con;
    
    public Conexion()
    {
        this.bd = "pcelmedic";
        this.pass = "root";
        this.user = "root";
        this.driver = "com.mysql.cj.jdbc.Driver";
        this.url = "jdbc:mysql://127.0.0.1/";
        Conectar();
        
    }

    /**
     *
     */
    public void Conectar()
    {
        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url+bd,user,pass);
            VerificarConexion();
        } catch (ClassNotFoundException | SQLException ex) {
            JOptionPane.showMessageDialog(null,"No se pudo conectar a la base de datos "+bd+" por el error: "+ex.getMessage());
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    public boolean VerificarConexion(){
        
        try {
            boolean conectado = con != null && !con.isClosed();
            if(!conectado)
            {
                JOptionPane.showMessageDialog(null,"ERROR DE CONEXION","",JOptionPane.ERROR_MESSAGE);
                        
            }
                
       return conectado;
       
        } catch (SQLException ex) {
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(null,"ERROR DE VERIFICACION DE CONEXION","",JOptionPane.ERROR_MESSAGE);
        }
        
        return false;
    }
    public void CerrarConnexion()
    {
        try {
            if(con != null && !con.isClosed())
            {
                con.close();
               // JOptionPane.showMessageDialog(null, "Conexion cerrada con exito");
            }
        } catch (SQLException ex) {
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, null, ex);
             JOptionPane.showMessageDialog(null, "Error: "+ex.getMessage());
        }
        finally
        {
            con=null;
        }
    }

     public Connection getConnection() { // Nombre más descriptivo
        return con;
    }
}
