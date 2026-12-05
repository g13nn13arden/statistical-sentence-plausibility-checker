/**
 * @(#)Main.java
 * @author Glenn Barden
 * @version Final 17/4/2010
 */

import javax.swing.* ;

public class Main extends GUI{

public static void main (String [] args){
JFrame frame = new GUI();
frame.getRootPane().setWindowDecorationStyle(JRootPane.PLAIN_DIALOG);
frame.setUndecorated(true);
frame.setVisible(true);
frame.setSize(500,140);
}
}
