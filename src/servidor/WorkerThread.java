package servidor;

import common.*;
import java.io.*;
import java.util.Random;

public class WorkerThread extends Thread {

    int id;
    Mensagem msg;
    String arquivo;
    FileSyncManager sync;

    public WorkerThread(int id, Mensagem msg, String arquivo, FileSyncManager sync) {
        this.id = id;
        this.msg = msg;
        this.arquivo = arquivo;
        this.sync = sync;
    }

    @Override
    public void run() {
        try {
            if (msg.tipo == TipoRequisicao.LEITURA) {
                processarLeitura();
            } else {
                processarEscrita();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processarLeitura() throws Exception {
        long linhas = new BufferedReader(new FileReader(arquivo)).lines().count();
        System.out.println("[SERVIDOR " + id + "] Arquivo possui " + linhas + " linhas");
    }

    private void processarEscrita() {

        sync.adicionarEscrita(() -> {
            try {
                Thread.sleep(new Random().nextInt(101) + 100);

                int x = msg.valor1;
                int y = msg.valor2;
                int z = mdc(x, y);

                String linha = "O MDC entre " + x + " e " + y + " é " + z;

                synchronized (WorkerThread.class) {
                    try (FileWriter fw = new FileWriter(arquivo, true)) {
                        fw.write(linha + "\n");
                    }
                }

                System.out.println("[SERVIDOR " + id + "] Escrita local: " + linha);

                // Solicita replicação para os outros servidores
                sync.replicarLinha(linha);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private int mdc(int a, int b) {
        while (b != 0) {
            int t = b;
            b = a % b;
            a = t;
        }
        return a;
    }
}
