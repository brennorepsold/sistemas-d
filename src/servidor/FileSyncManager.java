package servidor;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.ConcurrentLinkedQueue;

public class FileSyncManager {

    private final int id;
    private final String arquivo;
    private final ConcurrentLinkedQueue<Runnable> filaEscrita = new ConcurrentLinkedQueue<>();
    private boolean replicando = false;

    public FileSyncManager(int id, String arquivo) {
        this.id = id;
        this.arquivo = arquivo;
    }

    public synchronized void replicarLinha(String linha) {
        replicando = true;

        new Thread(() -> {
            try {
                enviarParaServidor(linha, 6001);
                enviarParaServidor(linha, 6002);
                enviarParaServidor(linha, 6003);

            } catch (Exception e) {
                e.printStackTrace();
            }

            synchronized (this) {
                replicando = false;
                processarFila();
            }

        }).start();
    }

    private void enviarParaServidor(String linha, int porta) {
        try {
            if (porta == 6000 + id) return; // não enviar para si mesmo

            Socket s = new Socket("localhost", porta);
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            out.writeUTF("#REPLICA#" + linha);
            s.close();

        } catch (Exception ignored) {}
    }

    public synchronized void adicionarEscrita(Runnable escrita) {
        if (replicando)
            filaEscrita.add(escrita);
        else
            escrita.run();
    }

    private synchronized void processarFila() {
        while (!replicando && !filaEscrita.isEmpty()) {
            filaEscrita.poll().run();
        }
    }

    public void aplicarReplica(String linha) throws Exception {
        synchronized (FileSyncManager.class) {
            try (FileWriter fw = new FileWriter(arquivo, true)) {
                fw.write(linha + "\n");
            }
        }
    }
}
