package balanceador;

import java.io.*;
import java.net.*;
import java.util.Random;
import common.*;

public class Balanceador {

    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(5000);
        System.out.println("[BALANCEADOR] Aguardando clientes...");

        // Conexões persistentes
        Socket s1 = new Socket("localhost", 6001);
        Socket s2 = new Socket("localhost", 6002);
        Socket s3 = new Socket("localhost", 6003);

        ObjectOutputStream out1 = new ObjectOutputStream(s1.getOutputStream());
        ObjectOutputStream out2 = new ObjectOutputStream(s2.getOutputStream());
        ObjectOutputStream out3 = new ObjectOutputStream(s3.getOutputStream());

        Random rnd = new Random();

        while (true) {

            Socket cliente = ss.accept();
            ObjectInputStream in = new ObjectInputStream(cliente.getInputStream());
            Mensagem msg = (Mensagem) in.readObject();
            cliente.close();

            if (msg.tipo == TipoRequisicao.ESCRITA) {
                int destino = rnd.nextInt(3) + 1;
                msg.servidorID = destino;

                if (destino == 1) out1.writeObject(msg);
                if (destino == 2) out2.writeObject(msg);
                if (destino == 3) out3.writeObject(msg);

                System.out.println("[BALANCEADOR] Escrita enviada ao Servidor " + destino);
            } 
            else {
                out1.writeObject(msg);
                out2.writeObject(msg);
                out3.writeObject(msg);

                System.out.println("[BALANCEADOR] Broadcast de leitura");
            }
        }
    }
}
