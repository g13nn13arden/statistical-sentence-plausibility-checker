/**
 * @(#)GUI.java
 * @author Glenn Barden
 * @version Final 17/4/2010
 */

import java.awt.* ;
import java.awt.event.* ;
import java.io.*;
import java.util.*;
import javax.swing.* ;

public class GUI extends JFrame{
private int threadResult;
//Initialise ArrayLists for wrong and correct words
ArrayList<String> wrongWords = new ArrayList<String>();
ArrayList<String> correctWords = new ArrayList<String>();
//Initialise string and double for least likely pair of words
Double leastLikely = 1.0;
String leastLikelyString = "";
//Set default smoothing as Witten Bell
int smoothing = 4;
//TIMERS
//Spelling timers
double startSpellTime;
double elapseSpellTime;
//Likelihood timers
double startLikelihoodTime;
double elapseLikelihoodTime;

//Import images
protected static ImageIcon createImageIcon(String path){
     java.net.URL imgURL = GUI.class.getResource(path);
     if (imgURL != null){
         return new ImageIcon(imgURL);
         }
        else{
         System.err.println("Image not found");
         return null;
         }
     }

     //GUI components
JButton spellCheck;
JButton likelihoodCheck;
JTextArea inputBox;

//Start GUI
public GUI(){
super("Spell Check and Sentence Likelihood Analyser Lite"); //Window title

JMenu fileMenu = new JMenu ("File"); //File menu
fileMenu.setMnemonic ('F');
JMenu toolsMenu = new JMenu ("Tools"); //Tools menu
toolsMenu.setMnemonic ('T');

//ADD ITEMS TO FILE MENU
//EXIT
JMenuItem exitItem = new JMenuItem ("Exit");
exitItem.setMnemonic ('x');
exitItem.setAccelerator(KeyStroke.getKeyStroke("alt F4"));
exitItem.setToolTipText("Close the current document, discarding any unsaved changes.");
fileMenu.add(exitItem);

//ADD ITEMS TO TOOLS MENU
//CLEAR ALL
JMenuItem clearItem = new JMenuItem ("Clear All");
clearItem.setMnemonic ('A');
clearItem.setToolTipText("Remove input text and output results. ");
toolsMenu.add(clearItem);
//LINE
toolsMenu.addSeparator();
//CHANGE SMOOTHING
JMenu changeSmoothing = new JMenu ("Change Smoothing");
changeSmoothing.setMnemonic ('O');
toolsMenu.add(changeSmoothing);
//SUBMENU IN CHANGE SMOOTHING
ButtonGroup group = new ButtonGroup();
//Uniform Event Space
JRadioButtonMenuItem uniformEventSpace = new JRadioButtonMenuItem("Uniform Event Space");
group.add(uniformEventSpace);
changeSmoothing.add(uniformEventSpace);
//Frequentist Event Space
JRadioButtonMenuItem frequentistEventSpace = new JRadioButtonMenuItem("Frequentist Event Space");
group.add(frequentistEventSpace);
changeSmoothing.add(frequentistEventSpace);
//MLE
JRadioButtonMenuItem maximumLikelihoodEstimation = new JRadioButtonMenuItem("Maximum Likelihood Estimation");
group.add(maximumLikelihoodEstimation);
changeSmoothing.add(maximumLikelihoodEstimation);
//PLUS-ONE
JRadioButtonMenuItem plusOne = new JRadioButtonMenuItem("Plus One");
group.add(plusOne);
changeSmoothing.add(plusOne);
//WITTEN-BELL
JRadioButtonMenuItem wittenBell = new JRadioButtonMenuItem("Witten Bell");
wittenBell.setSelected(true);
group.add(wittenBell);
changeSmoothing.add(wittenBell);
//GLENN-SMOOTHING
JRadioButtonMenuItem glennSmoothing = new JRadioButtonMenuItem("Glenn Smoothing");
group.add(glennSmoothing);
changeSmoothing.add(glennSmoothing);

//ACTION LISTENERS
//FILE MENU
//EXIT
exitItem.addActionListener(new ActionListener(){
public void actionPerformed(ActionEvent e){
int exit = JOptionPane.showConfirmDialog(inputBox, "Are you sure that you wish to exit?",
"Exit?", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
if (exit == JOptionPane.YES_OPTION){
System.exit(0);
}
else {
//No body to else loop
}
}
});

//TOOLS MENU
//CLEAR ALL
clearItem.addActionListener(new ActionListener(){
public void actionPerformed (ActionEvent event){
inputBox.setText("");
inputBox.setEditable(true);
wrongWords.clear();
correctWords.clear();
}
}
);
//CHANGE SMOOTHING
//RADIO BUTTONS
//Uniform Event Space
uniformEventSpace.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 0;
       }
     });
//Frequentist Event Space
frequentistEventSpace.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 1;
       }
    });
//MLE
maximumLikelihoodEstimation.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev) {
         smoothing = 2;
       }
     });
//PLUS-ONE
plusOne.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 3;
       }
     });
//WITTEN-BELL
wittenBell.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 4;
       }
     });
    //GLENN-SMOOTHING
glennSmoothing.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 5;
       }
     });

//Create JMenuBar
JMenuBar bar = new JMenuBar ();
setJMenuBar (bar);
//Add file, edit, tools and help to JMenuBar
bar.add (fileMenu);
bar.add (toolsMenu);

inputBox = new JTextArea(2,2);
inputBox.setLineWrap(true);
//Add Undo Manager to inputBox
JScrollPane inputScrollPane = new JScrollPane(inputBox);

spellCheck = new JButton ("Spell Check");
spellCheck.setMnemonic(KeyEvent.VK_S);
spellCheck.addActionListener(new ActionListener() {
   public void actionPerformed(ActionEvent e) {
   startSpellTime = System.currentTimeMillis(); //Start timer
   String enteredSentence = inputBox.getText();
     Checker spellcheck = new Checker(enteredSentence);
     new Thread (spellcheck).start();
     elapseSpellTime = System.currentTimeMillis()-startSpellTime; //End timer and subtract from start time
   }

} );

likelihoodCheck = new JButton ("Likelihood Check");
likelihoodCheck.addActionListener(new ActionListener() {
   public void actionPerformed(ActionEvent e) {
   startLikelihoodTime = System.currentTimeMillis(); //Start timer
     if (smoothing == 0){
     String enteredSentence = inputBox.getText();
     UES uescheck = new UES(enteredSentence);
     new Thread (uescheck).start();
     }
     else if (smoothing == 1){
     String enteredSentence = inputBox.getText();
     FES fescheck = new FES(enteredSentence);
     new Thread (fescheck).start();
     }
     else if (smoothing == 2){
     String enteredSentence = inputBox.getText();
     MLE mlecheck = new MLE(enteredSentence);
     new Thread (mlecheck).start();
     }
     else if (smoothing == 3){
     String enteredSentence = inputBox.getText();
     PlusOne plusonecheck = new PlusOne(enteredSentence);
     new Thread (plusonecheck).start();
     }
     else if (smoothing == 4){
     String enteredSentence = inputBox.getText();
     WittenBell wittenbellcheck = new WittenBell(enteredSentence);
     new Thread (wittenbellcheck).start();
     }
     else if (smoothing == 5){
     String enteredSentence = inputBox.getText();
     GlennSmoothing glenncheck = new GlennSmoothing(enteredSentence);
     new Thread (glenncheck).start();
     }
     elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop timer
   }
} );
likelihoodCheck.setMnemonic(KeyEvent.VK_L);

this.setSize(500,400);
this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

JPanel inputFlow = new JPanel();
inputFlow.setLayout (new BorderLayout());
inputFlow.add(inputScrollPane, BorderLayout.CENTER);

JPanel buttonPane = new JPanel();
buttonPane.setLayout (new FlowLayout());
buttonPane.add(spellCheck);
buttonPane.add(likelihoodCheck);

JPanel topPane = new JPanel();
topPane.setLayout(new BorderLayout());
topPane.add(inputFlow, BorderLayout.CENTER);
topPane.add(buttonPane, BorderLayout.SOUTH);
this.setContentPane(topPane);
}

}
//}END
