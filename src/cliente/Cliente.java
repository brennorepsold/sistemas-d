package cliente;

import java.io.*;
import java.net.*;
import java.util.Random;

import common.*;

public class Cliente {

    public static void main(String[] args) throws Exception {

        Random rnd = new Random();
        FileWriter log = new FileWriter("log_escritas.txt", true);

        while (true) {

            Socket s = new Socket("localhost", 5000);
            ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());

            boolean escrever = rnd.nextBoolean();

            if (escrever) {
                int v1 = rnd.nextInt(1_000_000) + 1;
                int v2 = rnd.nextInt(1_000_000) + 1;

                log.write(v1 + "," + v2 + "\n");
                log.flush();

                out.writeObject(new Mensagem(TipoRequisicao.ESCRITA, v1, v2));

            } else {
                out.writeObject(new Mensagem(TipoRequisicao.LEITURA));
            }

            s.close();

            Thread.sleep(rnd.nextInt(31) + 20); // 20–50 ms
        }
    }
}
