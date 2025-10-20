import javax.xml.stream.XMLStreamException;
import java.io.*;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class serial {

    public ArrayList<vehiculo> listaCoches;

    public static ResultSet readTable() {
        Connection conn = conexion.conectar();

        String consulta = "SELECT * FROM vehiculo";
        try {
            PreparedStatement query = conn.prepareStatement(consulta);
            ResultSet resultado = query.executeQuery();

            return resultado;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }


    public static void llenarTablaInventario() {
        Connection conn = conexion.conectar();

        ArrayList<objetoInventario> listaInventario = new ArrayList<objetoInventario>();

        listaInventario.add(new objetoInventario(1, 25000.00, 30000.00, 10));
        listaInventario.add(new objetoInventario(2, 40000.00, 50000.00, 12));
        listaInventario.add(new objetoInventario(3, 18000.00, 22000.00, 5));
        listaInventario.add(new objetoInventario(4, 60000.00, 70000.00, 8));
        listaInventario.add(new objetoInventario(5, 25000.00, 30000.00, 6));


        String consulta = "INSERT INTO InventarioTenda(IdVehiculo,PrezoMayorista,PrezoVenta,PorcentaxeOferta) " +
                "SELECT v.Id,?,?,? " +
                "FROM Vehiculo v " +
                "WHERE v.Id=?";

        try {
            PreparedStatement PreSt = conn.prepareStatement(consulta);

            for (objetoInventario obj : listaInventario) {
                PreSt.setDouble(1, obj.prezoMayorista);
                PreSt.setDouble(2, obj.prezoVenta);
                PreSt.setInt(3, obj.porcentaxeOferta);
                PreSt.setInt(4, obj.idVehiculo);

                PreSt.addBatch();
            }
            PreSt.executeBatch();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public static void llenarTabla() {
        Connection conn = conexion.conectar();

        String consulta = " INSERT INTO vehiculo(Modelo,Marca,Ano,Descripcion)VALUES" +
                "('Mustang','Ford','2021','Deportivos americanos icónicos')," +
                "('Model S','Tesla','2023','Sedán eléctrico de luxo con gran autonomía')," +
                "('Civic','Honda','2020','Compacto de gran fiabilidade')," +
                "('Corvette','Chevrolet','2022','Deportivo americano con motor V8')," +
                "('Prius','Toyota','2022','Híbrido de baixo consumo e ecolóxico.');";
        try {
            PreparedStatement query = conn.prepareStatement(consulta);
            query.execute();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            throw new RuntimeException(e);
        }


    }

    public static void actualizarPorcentajes() {
        Connection conn = conexion.conectar();
        String consulta = "UPDATE inventarioTenda " +
                "SET porcentaxeOferta = porcentaxeOferta + 15";

        try {
            PreparedStatement PRST = conn.prepareStatement(consulta);
            PRST.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public static void precioVenta() {
        Connection conn = conexion.conectar();
        String consulta = "SELECT " +
                " it.PrezoVenta, " +
                " it.PorcentaxeOferta," +
                " (it.PrezoVenta * (1 - it.PorcentaxeOferta / 100.0)) AS PrecioConDescuento " +
                "FROM " +
                " InventarioTenda it " +
                "JOIN " +
                " Vehiculo v ON it.IdVehiculo=v.Id " +
                "WHERE " +
                " v.Modelo= ? ";
        try {
            PreparedStatement PreST = conn.prepareStatement(consulta);
            PreST.setString(1, "Mustang");
            ResultSet rs = PreST.executeQuery();
            if (rs.next()) {

                System.out.println("El precio de venta es " + rs.getDouble("PrecioConDescuento"));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }


    public void crearFicheiro(ArrayList<vehiculo> listaCoches, File serialCoches) {


        try {
            FileOutputStream FOS = new FileOutputStream(serialCoches);
            ObjectOutputStream OOS = new ObjectOutputStream(FOS);

            OOS.writeObject(listaCoches);

            serialCoches.createNewFile();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }


    public void serializar() {
        File archivo = new File("E:\\DAM\\ad\\RepasoExamen1\\SerialCoches.ser");
        ArrayList<vehiculo> listaVehiculos = new ArrayList<vehiculo>();
        ResultSet resultado = readTable();

        int id;
        String marca;
        String modelo;
        int ano;
        String descripcion;


        try {
            while (resultado.next()) {
                id = resultado.getInt(1);
                marca = resultado.getString("marca");
                modelo = resultado.getString("modelo");
                ano = resultado.getInt("ano");
                descripcion = resultado.getString("descripcion");

                vehiculo coche = new vehiculo(id, marca, modelo, ano, descripcion);
                listaVehiculos.add(coche);
            }

            crearFicheiro(listaVehiculos, archivo);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }

    public void deserializar(File archivoSerial) {
        File archivo = archivoSerial;
        ArrayList<vehiculo> listaDeserializada = null;
        String ficheroTexto = "";



        try {
            FileInputStream FIS = new FileInputStream(archivo);
            ObjectInputStream OIS = new ObjectInputStream(FIS);

            try {
                listaDeserializada = (ArrayList<vehiculo>) OIS.readObject();
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        for (vehiculo vehiculo : listaDeserializada) {
            ficheroTexto += ("\n Coche: " + vehiculo.marca + " " + vehiculo.modelo + " " + vehiculo.ano);
            ficheroTexto += ("\n Descripcion :" + vehiculo.descripcion);
        }

        try {
            FileOutputStream FOS= new FileOutputStream(new File("/home/dam/ad/RepasoExamen1/vehiculo.txt"));
            FOS.write(ficheroTexto.getBytes());
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    public static void main(String[] args) {
        File archivo = new File("E:\\DAM\\ad\\RepasoExamen1\\SerialCoches.ser");
        serial ser = new serial();
        ser.serializar();
        System.out.println("OFERTAS COCHES");
        actualizarPorcentajes();
        precioVenta();
        ser.deserializar(archivo);


    }
}
