import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class xml {
    File arquivo;

    public xml() throws XMLStreamException, SQLException {

        this.arquivo = new File("E:\\DAM\\ad\\RepasoExamen1\\SerialCoches.xml");
        crearXMLStreamWriter();
        crearXML();
    }

    public XMLStreamWriter crearXMLStreamWriter() {

        try {
            FileWriter FIW = new FileWriter(this.arquivo);
            XMLOutputFactory XMLOF = XMLOutputFactory.newInstance();
            XMLStreamWriter XMLSW = XMLOF.createXMLStreamWriter(FIW);
            return XMLSW;
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (XMLStreamException e) {
            throw new RuntimeException(e);

        }
    }

    public void crearXML() throws XMLStreamException, SQLException {

        ResultSet resultadoLecturaTabla = serial.readTable();
        XMLStreamWriter XMLSW = crearXMLStreamWriter();
        XMLSW.writeStartDocument("1.0");
        XMLSW.writeStartElement("Coches");

        while (resultadoLecturaTabla.next()) {

            XMLSW.writeCharacters("\n");
            XMLSW.writeCharacters("\t");

            XMLSW.writeStartElement("ID");
            XMLSW.writeCharacters(String.valueOf(resultadoLecturaTabla.getInt(1)));
            XMLSW.writeEndElement();

            XMLSW.writeCharacters("\n");

            XMLSW.writeStartElement("Marca");
            XMLSW.writeCharacters(resultadoLecturaTabla.getString("marca"));
            XMLSW.writeEndElement();

            XMLSW.writeCharacters("\n");
            XMLSW.writeCharacters("\t");

            XMLSW.writeCharacters("\n");

            XMLSW.writeStartElement("Modelo");
            XMLSW.writeCharacters(resultadoLecturaTabla.getString("modelo"));
            XMLSW.writeEndElement();
            XMLSW.writeCharacters("\n");
            XMLSW.writeCharacters("\t");


            XMLSW.writeCharacters("\n");

            XMLSW.writeStartElement("Ano");
            XMLSW.writeCharacters(String.valueOf(resultadoLecturaTabla.getInt("ano")));
            XMLSW.writeEndElement();
            XMLSW.writeCharacters("\n");
            XMLSW.writeCharacters("\t");


            XMLSW.writeCharacters("\n");
            XMLSW.writeStartElement("Descripcion");
            XMLSW.writeCharacters(resultadoLecturaTabla.getString("descripcion"));
            XMLSW.writeEndElement();
            XMLSW.writeCharacters("\n");
            XMLSW.writeCharacters("\t");

        }
        XMLSW.writeEndElement();
        XMLSW.writeEndDocument();

        try {
            this.arquivo.createNewFile();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

//

}