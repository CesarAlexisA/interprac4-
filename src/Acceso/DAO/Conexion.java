/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Acceso.DAO;

import Acceso.DTO.DatosDTO;
import java.sql.ResultSet;
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author alexi
 */
public final class Conexion {

    private final String DB = "interpro";
    private final String usr = "root";
    private final String pwd = "";
    private final String puerto = "3306";
    // El String de conexión es más limpio y no necesita tantos parámetros
    private final String url = "jdbc:mysql://localhost:" + puerto + "/" + DB;
    private Connection conexion = null; // La inicializamos a null
    
    private final List<DatosDTO> listadatos = new ArrayList<>();
    public boolean LeerDatos;

    // Constructor que inicializa la conexión automáticamente
    public Conexion() {
        abrirconexion();
    }

    public void abrirconexion() {
        try {
            // Este registro de la clase del driver ya no es estrictamente necesario en JDBC 4.0+
            // Class.forName("com.mysql.cj.jdbc.Driver"); 
            conexion = DriverManager.getConnection(url, usr, pwd);
            System.out.println("Conexión exitosa a la base de datos."); // Mensaje para verificar la conexión
        } catch (SQLException ex) {
            // Se registra el error si la conexión falla
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, "Error al abrir la conexión", ex);
        }
    }

    public void cerrarconexion() {
        try {
            // Solo intentamos cerrar la conexión si no es nula y no está cerrada
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("Conexión cerrada."); // Mensaje para verificar que se cerró
            }
        } catch (SQLException ex) {
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, "Error al cerrar la conexión", ex);
        }
    }

    public boolean LeerDatos() {
        boolean estado = true;
        PreparedStatement ps = null; // Inicializamos a null para el bloque finally
        ResultSet rs = null; // Inicializamos a null para el bloque finally
        
        try {
            // Aquí 'conexion' ya no es null porque la inicializamos en el constructor
            // Eliminamos el espacio innecesario " * from Datos" -> "* from Datos"
            ps = conexion.prepareStatement("select * from Datos"); 
            rs = ps.executeQuery();
            
            while (rs.next()) {
                DatosDTO datosdto = new DatosDTO();
                datosdto.setId(rs.getInt("id"));
                datosdto.setNombre(rs.getString("Nombre"));
                datosdto.setEdad(rs.getInt("edad"));
                datosdto.setCorreo(rs.getString("Correo"));
                listadatos.add(datosdto);
            }
        } catch (SQLException ex) {
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, "Error en la consulta", ex);
            estado = false;
        } finally {
            // *** IMPORTANTE: Cierra los recursos en un bloque finally ***
            // Esto asegura que los recursos se cierren incluso si hay un error
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (SQLException ex) {
                Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, "Error al cerrar recursos", ex);
            }
            // La conexión se puede cerrar fuera de este método si se usa en varios lugares
            // o aquí mismo, dependiendo de la arquitectura de tu aplicación
            cerrarconexion();
        }
        return estado;
    }
    
    public boolean GuardarDatos(DatosDTO datosDTO){
        try {
            PreparedStatement ps;
            ps = conexion.prepareStatement("insert into Datos(Nombre,edad,CORREO) values (?,?,?)");
            ps.setString(1, datosDTO.getNombre());
            ps.setInt(2, datosDTO.getEdad());
            ps.setString(3, datosDTO.getCorreo());
            ps.execute();
            
        } catch (SQLException ex) {
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }
    
    public boolean ActualizaDatos(DatosDTO datosDTO){
       PreparedStatement ps;
        try {
            ps = conexion.prepareStatement("update Datos set Nombre = ?, edad = ?, Correo = ? where id = ?");
            ps.setString(1, datosDTO.getNombre());
            ps.setInt(2, datosDTO.getEdad());
            ps.setString(3, datosDTO.getCorreo());
            ps.setInt(4, datosDTO.getId());
            ps.execute();
        } catch (SQLException ex) {
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }
    
    public boolean BorrarDatos(int id){
        PreparedStatement ps;
        try {
            ps = conexion.prepareStatement("delete from Datos where id = ?");
            ps.setInt(1, id);
            ps.execute();
        } catch (SQLException ex) {
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public List<DatosDTO> Listado() {
        return listadatos;
    }
}

