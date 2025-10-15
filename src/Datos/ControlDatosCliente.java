package Datos;

import Conexion.Conexion;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JOptionPane;
public class ControlDatosCliente {
    
    private final Conexion conectar;
    
    private Connection con;
    
    
    public ControlDatosCliente() {
        conectar = new Conexion();
        
        con = conectar.getConnection(); // ¡IMPORTANTE: Obtener la conexión!
        
    }
    
    // MÉTODO DE BÚSQUEDA POR CÉDULA
    public Cliente buscarPorCedula(int cedula) {
        
        
        // Validar conexión primero
        if (!conectar.VerificarConexion()) {
            JOptionPane.showMessageDialog(null, 
                "No hay conexión a la base de datos. No se puede realizar la búsqueda.");
            return null;
        }
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        //intentamois realizar el Query
        try {
            String sql = "SELECT * FROM cliente WHERE cedula = ?";
            ps = con.prepareStatement(sql);
            ps.setInt(1, cedula);
            rs = ps.executeQuery();
            
            if (rs.next()) {
                // Cliente encontrado, llenar objeto cliente
                Cliente clienteEncontrado = new Cliente();
                clienteEncontrado.setCedula(rs.getInt("cedula"));
                clienteEncontrado.setNombre(rs.getString("nombre"));
                clienteEncontrado.setTelefono(rs.getString("celular"));
                clienteEncontrado.setCorreo(rs.getString("email"));
                
                return clienteEncontrado;
                
            } else {
                
                return null;
            }
            //Exception con error 
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Error al buscar cliente: " + e.getMessage());
            return null;
        } finally {
            cerrarRecursos(ps, rs);
        }
    }
    
    public boolean validarDatos(int cedula, String nombre, String celular, String email) {
        // Validar que la cédula sea positiva
        if (cedula <= 0) {
            JOptionPane.showMessageDialog(null, "La cédula debe ser un número positivo");
            return false;
        }
        
        // Validar que el nombre no esté vacío
        if (nombre == null || nombre.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "El nombre es obligatorio");
            return false;
        }
        
        // Validar formato de email básico
        if (email != null && !email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(null, "El email no tiene formato válido");
            return false;
        }
        
        // Validar celular 
        if (celular != null && !celular.trim().isEmpty() && celular.length() <10) {
            JOptionPane.showMessageDialog(null, "El celular debe tener 10 dígitos");
            return false;
        }
        
        return true;
    }
    
    // Método insertar 
    public boolean insertar(int cedula, String nombre, String celular, String email) {
       
        // Primero validar los datos
        if (!validarDatos(cedula, nombre, celular, email)) {
            return false;
        }
        //Verificar la conexion a la base de datos
        if (!conectar.VerificarConexion()) {
            JOptionPane.showMessageDialog(null,"No hay conexión a la base de datos. No se puede insertar el cliente.");
            return false;
        }
        
        // Verificar si ya existe un cliente con esa cédula
        if (buscarPorCedula(cedula) != null) {
            JOptionPane.showMessageDialog(null,"El usuario con cedula "+cedula+" ya existe. Se actualizarán los datos");        
                 
                        boolean update = actualizar(cedula, nombre, celular, email);
                        if(update){
                           // JOptionPane.showMessageDialog(null, "Registro completo");
                            return true;
                        }
        }
        
        PreparedStatement ps = null;
        
        try {
            String sql = "INSERT INTO cliente (cedula, nombre, celular, email) VALUES (?, ?, ?, ?)";
            ps = con.prepareStatement(sql);
            ps.setInt(1, cedula);
            ps.setString(2, nombre.trim());
            ps.setString(3, celular != null ? celular.trim() : null);
            ps.setString(4, email != null ? email.trim() : null);
            
            int resultado = ps.executeUpdate();
            
            if (resultado > 0) {
                JOptionPane.showMessageDialog(null,"Cliente registrado correctamente");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "No se pudo insertar el cliente");
                return false;
            }
            
        } catch (SQLException e) {
            // Manejar errores específicos de SQL
            if (e.getErrorCode() == 1062) { // Código para duplicados en MySQL
                JOptionPane.showMessageDialog(null, 
                    "Ya existe un cliente con esta cédula", 
                    "Error de Duplicado", JOptionPane.ERROR_MESSAGE);
               
            } else {
                JOptionPane.showMessageDialog(null, 
                    "Error de base de datos: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        } finally {
            cerrarRecursos(ps, null);
        }
    }
    
    // Método actualizar
    public boolean actualizar(int cedula, String nombre, String celular, String email) {
        if (!validarDatos(cedula, nombre, celular, email)) {
            return false;
        }
        
        if (!conectar.VerificarConexion()) {
            JOptionPane.showMessageDialog(null, 
                "No hay conexión a la base de datos.", 
                "Error de Conexión", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        PreparedStatement ps = null;
        
        try {
            String sql = "UPDATE cliente SET nombre = ?, celular = ?, email = ? WHERE cedula = ?";
            ps = con.prepareStatement(sql);
            ps.setString(1, nombre.trim());
            ps.setString(2, celular != null ? celular.trim() : null);
            ps.setString(3, email != null ? email.trim() : null);
            ps.setInt(4, cedula);
            
            int resultado = ps.executeUpdate();
            
            if (resultado > 0) {
                JOptionPane.showMessageDialog(null, 
                    "Cliente actualizado correctamente", 
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                JOptionPane.showMessageDialog(null, 
                    "No se encontró el cliente para actualizar", 
                    "Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Error al actualizar cliente: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            cerrarRecursos(ps, null);
        }
    }
    
    // Método eliminar
    public boolean eliminar(int cedula) {
        if (!conectar.VerificarConexion()) {
            JOptionPane.showMessageDialog(null, 
                "No hay conexión a la base de datos.", 
                "Error de Conexión", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        PreparedStatement ps = null;
        
        try {
            String sql = "DELETE FROM cliente WHERE cedula = ?";
            ps = con.prepareStatement(sql);
            ps.setInt(1, cedula);
            
            int resultado = ps.executeUpdate();
            
            if (resultado > 0) {
                JOptionPane.showMessageDialog(null, 
                    "Cliente eliminado correctamente", 
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                JOptionPane.showMessageDialog(null, 
                    "No se encontró el cliente para eliminar", 
                    "Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Error al eliminar cliente: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            cerrarRecursos(ps, null);
        }
    }
    //metodo para seleccionar todos los datos de los clientes
    public ResultSet CargarDatos()
    {
        if (!conectar.VerificarConexion()) {
            JOptionPane.showMessageDialog(null, 
                "No hay conexión a la base de datos.", 
                "Error de Conexión", JOptionPane.ERROR_MESSAGE);
            
        }
        
        try {
           
            String sql = "SELECT * FROM cliente";
            Statement st;
            con = conectar.getConnection();
            st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            return rs;
            
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "No se pueden encontrar datos: " + e.getMessage(), 
                "Error de Búsqueda", JOptionPane.ERROR_MESSAGE);
            return null;
        
        }
        
    }
    // metodo para cerrar los recursos
    private void cerrarRecursos(PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar recursos: " + e.getMessage());
        }
    }
    
    public void cerrarConexion() {
        if (conectar != null) {
            conectar.CerrarConnexion();
        }
    }
}