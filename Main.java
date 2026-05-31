import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) {
        Immeuble im = new Immeuble();

        Ascenseur asc = new Ascenseur(im);
        new Thread(asc).start();

        ExecutorService exec = Executors.newFixedThreadPool(10);

        new Thread(() -> {
            int id=0;
            while(true){
                int d=(int)(Math.random()*5);
                int dest;
                do{ dest=(int)(Math.random()*5);}while(dest==d);

                exec.execute(new Personne(id++,d,dest,im));

                try{Thread.sleep(1500);}catch(Exception e){}
            }
        }).start();

        javax.swing.SwingUtilities.invokeLater(() -> new GUI(im,asc));
    }
}
