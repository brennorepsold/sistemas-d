package servidor;

import java.io.*;
import java.net.*;
import common.*;

public class Servidor {

    public static void main(String[] args) throws Exception {

        int id = Integer.parseInt(args[0]);
        int porta = 6000 + id;
        String arquivo = "data/server" + id + ".txt";

        File f = new File(arquivo);
        f.getParentFile().mkdirs();
        f.createNewFile();

        FileSyncManager sync = new FileSyncManager(id, arquivo);

        ServerSocket ss = new ServerSocket(porta);
        System.out.println("[SERVIDOR " + id + "] Online na porta " + porta);

        while (true) {
            Socket sock = ss.accept();

            ObjectInputStream in = new ObjectInputStream(sock.getInputStream());

            while (true) {
                try {
                    Mensagem msg = (Mensagem) in.readObject();
                    new WorkerThread(id, msg, arquivo, sync).start();
                } catch (EOFException e) {
                    break;
                }
            }

            sock.close();
        }
    }
}
