import java.sql.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        String url="jdbc:oracle:thin:@localhost:1521:xe";
        String user="RIBERA";
        String password="ribera";
        Scanner sc=new Scanner(System.in);

        System.out.println("Introduce el numero de la etapa:");
        int etapa=sc.nextInt();
        sc.nextLine();
        System.out.println("Introduce el origen de la etapa:");
        String origen=sc.nextLine();
        System.out.println("Introduce el destino de la etapa:");
        String destino=sc.nextLine();
        System.out.println("¿Cuanta distancia tiene?(km)");
        double distancia =sc.nextDouble();
        sc.nextLine();
        System.out.println("¿Cuando se realiza?(DD/MM/YYYY)");
        String fecha =sc.nextLine();

        try (Connection conn = DriverManager.getConnection(url,user,password)){
            conn.setAutoCommit(false);
            try {
                //Insertar Etapa
                String insertEtapa = "INSERT INTO etapa (NUMERO, ORIGEN, DESTINO, DISTANCIA_KM, FECHA)" +
                        " VALUES (?,?,?,?,TO_DATE(?,'DD/MM/YYYY'))";
                PreparedStatement pstmt = conn.prepareStatement(insertEtapa);
                pstmt.setInt(1, etapa);
                pstmt.setString(2, origen);
                pstmt.setString(3, destino);
                pstmt.setDouble(4, distancia);
                pstmt.setString(5, fecha);
                pstmt.executeUpdate();

                //Obtener ciclistas
                List<Integer> ciclistas = new ArrayList<>();
                String SQLCiclista="SELECT ID_CICLISTA FROM CICLISTA";
                ResultSet rs = conn.createStatement().executeQuery(SQLCiclista);
                while (rs.next()) {
                    ciclistas.add(rs.getInt("ID_CICLISTA"));
                }
                int total = ciclistas.size();

                //Generar Posiciones (que no se repitan)
                List<Integer> posiciones = new ArrayList<>();
                for (int i=1; i<=total; i++) {
                    posiciones.add(i);
                }
                Collections.shuffle(posiciones);

                //Insertamos participacion
                String Participacion="INSERT INTO PARTICIPACION (ID_CICLISTA,NUMERO_ETAPA,POSICION,PUNTOS) VALUES (?,?,?,?)";
                PreparedStatement pstmtParticipacion = conn.prepareStatement(Participacion);
                for (int i=0; i<total; i++) {
                    int idCiclista=ciclistas.get(i);
                    int posicion=posiciones.get(i);
                    int puntos;

                    switch (posicion) {
                        case 1:
                            puntos=100;
                            break;
                        case 2:
                            puntos=90;
                            break;
                        case 3:
                            puntos=80;
                            break;
                        case 4:
                            puntos=70;
                            break;
                        case 5:
                            puntos=60;
                            break;
                        default:
                            puntos=0;
                    }
                    pstmtParticipacion.setInt(1, idCiclista);
                    pstmtParticipacion.setInt(2, etapa);
                    pstmtParticipacion.setInt(3, posicion);
                    pstmtParticipacion.setInt(4, puntos);
                    pstmtParticipacion.executeUpdate();
                }
                conn.commit();

                System.out.println("Datos guardados correctamente");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Error, se cancela la transacción");
                e.printStackTrace();
            }

        }catch (SQLException e){
            System.out.println("ERROR: "+e.getMessage());
        }
    }
}
