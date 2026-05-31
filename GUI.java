import javax.swing.*;
import java.awt.*;

public class GUI extends JFrame{
    Immeuble im;
    Ascenseur asc;
    JLabel[] labels=new JLabel[5];

    public GUI(Immeuble im,Ascenseur asc){
        this.im=im;
        this.asc=asc;

        setTitle("Ascenseur Simulation");
        setSize(300,500);
        setLayout(new GridLayout(5,1));

        for(int i=4;i>=0;i--){
            labels[i]=new JLabel();
            add(labels[i]);
        }

        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        new Timer(500,e->update()).start();
    }

    void update(){
        for(int i=0;i<5;i++){
            labels[i].setText("Etage "+i+" | attente="+im.etages[i].file.size()+
                    (asc.etage==i?"  [ASCENS]":""));
        }
    }
}
