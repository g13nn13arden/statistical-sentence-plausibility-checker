/**
 * @(#)Application.java
 * @author Glenn Barden
 * @version 1.00 2010/3/31
 */

//Import
import java.awt.* ;
import java.awt.event.* ;
import java.awt.print.*;
import java.io.*;
import java.util.*;
import javax.swing.* ;
import javax.swing.filechooser.*;
import javax.swing.undo.UndoManager;

public class Application extends JFrame implements ActionListener{
//Application components
JButton spellCheck;
JButton likelihoodCheck;
JLabel colourOutput = new JLabel();
JLabel nameLabel;
JTextArea inputBox;
JTextArea outputBox;
//Images
ImageIcon green = createImageIcon("green.png");
ImageIcon red = createImageIcon("red.png");
ImageIcon blank = createImageIcon("blank.png");
//Undo manager
UndoManager um;
//Import dictionary
File dictionary = new File("Dictionary.txt");
StringBuffer contents = new StringBuffer();
BufferedReader dictionaryReader = null;
StringBuffer contents2 = new StringBuffer();
BufferedReader reader2 = null;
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
     java.net.URL imgURL = Application.class.getResource(path);
     if (imgURL != null){
         return new ImageIcon(imgURL);
         }
        else{
         System.err.println("Image not found");
         return null;
         }
     }

//BEGIN SPELL CHECK
/**
 * @Pre-Condition
 * A string must be input
 * @Post-Condition
 * A result must be displayed corresponding to the input
 */
public void actionPerformed(ActionEvent event){
if (event.getSource () == spellCheck){
wrongWords.clear();
correctWords.clear();
startSpellTime = System.currentTimeMillis(); //Start timer
String enteredSentence = inputBox.getText();
//Read from file Dictionary.txt
try{
dictionaryReader = new BufferedReader(new FileReader(dictionary));
String text = null;
while ((text = dictionaryReader.readLine()) != null){
contents.append(text).append(System.getProperty("line.separator"));
}
}
catch (FileNotFoundException e){
e.printStackTrace();
}
catch (IOException e){
e.printStackTrace();
}
finally{
try{
if (dictionaryReader != null){
dictionaryReader.close();
}
}
catch (IOException e){
e.printStackTrace();
}
}
//Transform dictionary into a string
String dictionary = contents.toString();
//Remove punctuation from input string
String enteredSentenceNoStops = enteredSentence.replace (".", "");
String enteredSentenceNoCommas = enteredSentenceNoStops.replace (",", "");
      String enteredSentenceNoExclamation = enteredSentenceNoCommas.replace ("!", "");
      String enteredSentenceNoQuestion = enteredSentenceNoExclamation.replace ("?", "");
      String enteredSentenceNoSpeech = enteredSentenceNoQuestion.replace ("\"", "");
      String wholeSentence = enteredSentenceNoSpeech.replace ("-", " ");
      String[] words = wholeSentence.toLowerCase().split (" ");

         for (int i=0; i < words.length; i++){ //Loop through the input string
        if (words[i].isEmpty()){
         wrongWords.add("EMPTY STRING"); //If no input, set the unique empty string value
         }
        else if (dictionary.contains(words[i])){
         correctWords.add(words[i]);
        }
        else{
         wrongWords.add(words[i]);
         }
         }

        if (wrongWords.isEmpty()){ //Accept
         outputBox.setText("The string \"" + enteredSentence + "\" is accepted. All words
within the string are in the dictionary.");
        likelihoodCheck.setEnabled(true);
        colourOutput.setIcon(green);
        inputBox.setEditable(false);
         }
        else if (wrongWords.contains("EMPTY STRING")){ //Reject unique empty string
         outputBox.setText("No string has been entered.");
         colourOutput.setIcon(red);
         inputBox.setEditable(true);
         }
        else if (wrongWords.size()==1){ //Reject single spelling mistake
         outputBox.setText("The string \"" + enteredSentence + "\" is rejected because
there is a spelling mistake in this document.\n" + "The word: \""+wrongWords.get(0)
+"\" is spelt incorrectly.");
         likelihoodCheck.setEnabled(false);
         colourOutput.setIcon(red);
         }
        else{ //Reject multiple spelling mistake
         outputBox.setText("The string is rejected because there are "+wrongWords.size()
+" spelling mistakes in this document.\n" + "The word: \""+wrongWords.get(0)
+ "\" is the first mistake.");
         likelihoodCheck.setEnabled(false);
         colourOutput.setIcon(red);
         }
        elapseSpellTime = System.currentTimeMillis()-startSpellTime; //End timer
and subtract from start time
        }

        //BEGIN LIKELIHOOD CHECK
        /**
 * @Pre-Condition
 * A string must be input
 * @Post-Condition
 * A result must be displayed corresponding to the input. This result must consist of:
 * Numerical Answer between 0 and 1
 * Colour output icon
 * Text corresponding to the correctness
 */

        if (event.getSource () == likelihoodCheck){
        startLikelihoodTime = System.currentTimeMillis(); //Start likelihood timer
        //DOUBLES
        //Initial smoothing results = 1
Double FES = 1.0;
Double UES = 1.0;
Double MLE = 1.0;
Double plusOne = 1.0;
    Double WittenBellCalculator = 1.0;
    Double GlennCalculator = 1.0;
    //Information about the corpora
    Double V = 1000000.0; //Number of words in Brown Corpus
    Double sumOfSingleCorpus = 769460.0; //Sum of all values in SingleCorpus.txt
    Double sumOfDoubleCorpus = 406942.0; //Sum of all values in DoubleCorpus.txt
    //Threshold Values
Double thresholdValueUES = 0.000000000000000000000000000000000000000001;
    Double thresholdValueFES = 0.0000000000036834356959525;
    Double thresholdValueMLE = 0.00000000270200990978616;
    Double thresholdValuePlusOne = 0.000000000000002153;
    Double thresholdValueWB = 0.000000000000000119861639910954;
    Double thresholdValueGS = 0.000000000000000000000000000579;

    //Miscellaneous Doubles
Double power = 1.0;
Double ZValueInt = 1.0;
    Double NValueInt = 1.0;
    Double TValueInt = 1.0;
Double numeratorIntFES = 1.0;
Double numeratorInt =1.0;
    Double denominatorInt =1.0;
    Double countValue = 1.0;

    //INTS
    int length = 0;
    int offset = 1;
int counterFES = 0;
int linecount = 0;
int linecount2= 0;
int counter = 1;
int counter2 = 0;

//STRINGS
    String line;
    String line2;
    String lineWB;
    String lineWBNew;
    String lineGS;
    String lineGSNew;
    String delimiter = "%";
    String acceptedEnteredSentence = inputBox.getText();
    String convert;
    String[] numeratorFES;
    String[] numerator;
    String[] denominator;

    //Remove all punctuation from the accepted input string
        String enteredSentenceNoStops = acceptedEnteredSentence.replace (".", "");
String enteredSentenceNoCommas = enteredSentenceNoStops.replace (",", "");
    String enteredSentenceNoExclamation = enteredSentenceNoCommas.replace ("!", "");
    String enteredSentenceNoQuestion = enteredSentenceNoExclamation.replace ("?", "");
    String enteredSentenceNoSpeech = enteredSentenceNoQuestion.replace ("\"", "");
    String wholeSentence = enteredSentenceNoSpeech.replace ("-", " ");
        String[] words = wholeSentence.toLowerCase().split(" ");

         //Calculate the length of input string
         for(int i = 0; i <words.length;i++){
     length++;
}

//Begin for loop to split input into single and two-word strings
for (int i=length; i>1 ; i--){
       String w0 = words[i-2];
       String w1 = words[i-1];
       String w0w1 = new String(w0+ " " +w1);

/**
 * @UES Smoothing
 * Takes the length of the input and performs the calculation 1/V^{length}
 * Results checked and verified 10/4
 * @author Glenn Barden
 * @version Final
 */

       if (smoothing == 0){ //Start uniform event space (UES)
convert = Integer.toString(length);
power = Double.parseDouble(convert);
UES = (1.0/Math.pow(V,power));
leastLikelyString = "UES";
if (UES>=thresholdValueUES){ //likely
   outputBox.setText("UES: The probability of this sentence is: "+UES
+". This sentence is likely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(green);
         inputBox.setEditable(false);
   }
   else{ //unlikely
   outputBox.setText("UES: The probability of this sentence is: "+UES
+". This sentence is unlikely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(red);
         inputBox.setEditable(false);
   }
elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop timer
break;
} //End uniform event space (UES)

/**
 * @FES Smoothing
 * Takes each word individually and compares with the result for that word in
’SingleCorpus.txt’
 * The number retrieved is then divided by the sumOfSingleCorpus
 * ’Zero’ results checked and verified 10/4
 * ’Non-zero’ results checked and verified 10/4
 * @author Glenn Barden
 * @version Final
 */

else if (smoothing == 1){ //Start frequentist event space (FES)
String[] wordsFES = wholeSentence.toLowerCase().split(" ");
for (int j=length-1; j>-1 ; j--){
try{
     FileInputStream fstream3 = new FileInputStream("SingleCorpus.txt");
    DataInputStream FESCalculation = new DataInputStream(fstream3);
     BufferedReader brSingleDictionary = new BufferedReader
(new InputStreamReader(FESCalculation));
     while ((line2 = brSingleDictionary.readLine()) != null){
       linecount2++;
       numeratorFES=(line2.split(delimiter));
       if(numeratorFES[0].equals(wordsFES[j])){
       numeratorIntFES = Double.parseDouble(numeratorFES[1]);
       FES = FES*(numeratorIntFES/sumOfSingleCorpus);
       if ((numeratorIntFES/sumOfSingleCorpus)<leastLikely){
       leastLikely = (numeratorIntFES/sumOfSingleCorpus);
       leastLikelyString = w0w1;
       }
       else {
       //no body to else loop
       }
       counterFES++;
       break;
       }
       else if (!numeratorFES[0].equals(wordsFES[j])) {
       leastLikelyString = w0w1;
       }
       }
     }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }
}
if (FES>=thresholdValueFES && counterFES == length){ //likely
   outputBox.setText("FES: The probability of this sentence is: "+FES
+". This sentence is likely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(green);
         inputBox.setEditable(false);
   }
   else if (counterFES != length){ //unlikely
   outputBox.setText("FES: The probability of this sentence is: 0.
This sentence is unlikely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(red);
         inputBox.setEditable(false);
   }
else{ //unlikely
   outputBox.setText("FES: The probability of this sentence is: "+FES
+". This sentence is unlikely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(red);
         inputBox.setEditable(false);
   }
elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop timer
break;
} //End frequentist event space (FES)

/**
 * @MLE Smoothing
 * Takes each two word substring and compares with the result for those two words together
in ’DoubleCorpus.txt’
 * Then takes the first word of each two word substring and compares with the result for
that word in ’SingleCorpus.txt’
 * If the word is not found in the singleCorpus, there is no chance of any result apart
from 0 and so the counter placed here
 *
    ensures that if not every word is found, the result cannot be anything apart from 0
 * ’Zero’ results checked and verified 11/4
 * ’Non-zero’ results checked and verified 11/4
 * @author Glenn Barden
 * @version Final
 */

       else if (smoothing == 2){ //Start maximum likelihood estimation (MLE)
       try{
     FileInputStream fstream = new FileInputStream("DoubleCorpus.txt");
    DataInputStream in = new DataInputStream(fstream);
     BufferedReader brDictionary = new BufferedReader(new InputStreamReader(in));
     while ((line = brDictionary.readLine()) != null){
       linecount++;
       numerator=(line.split(delimiter));
       if(numerator[0].equals(w0w1)){
       numeratorInt = Double.parseDouble(numerator[1]);
       break;
       }
       else{
       numeratorInt = 0.0;
       }
       }
     }
     catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       try{
     FileInputStream fstream2 = new FileInputStream("SingleCorpus.txt");
    DataInputStream mate = new DataInputStream(fstream2);
     BufferedReader brSingleDictionary = new BufferedReader(new InputStreamReader(mate));
     while ((line2 = brSingleDictionary.readLine()) != null){
       linecount2++;
       denominator=(line2.split(delimiter));
       if(denominator[0].equals(w0)){
       denominatorInt = Double.parseDouble(denominator[1]);
       MLE = MLE*(numeratorInt/denominatorInt);
   if ((numeratorInt/denominatorInt)<leastLikely){
       leastLikely = (numeratorInt/denominatorInt);
       leastLikelyString = w0w1;
       }
       else {
       //no body to else loop
       }
       counter++;
       break;
       }
       else{
       denominatorInt = 0.0;
       }
       }
     }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }
   if (MLE>=thresholdValueMLE && counter == length){ //likely
   outputBox.setText("MLE: The probability of this sentence is: "+MLE
+". This sentence is likely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(green);
         inputBox.setEditable(false);
   }
else if (counter != length || MLE == 0.0){ //unlikely with zero probability
   outputBox.setText("MLE: The probability of this sentence is: 0.
This sentence is unlikely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(red);
         inputBox.setEditable(false);
         leastLikelyString = "MLE";
}
   else{ //unlikely with non-zero probability
   outputBox.setText("MLE: The probability of this sentence is: "+MLE
+". This sentence is unlikely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(red);
         inputBox.setEditable(false);
   }
   elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop timer
} //End maximum likelihood estimation (MLE)

/**
 * @PlusOne Smoothing
 * Takes each two word substring and compares with the result for those two words
together in ’DoubleCorpus.txt’
 * Then takes the first word of each two word substring and compares with the result for
that word in ’SingleCorpus.txt’
 * The result here, unlike MLE can never equal zero
 * Once the checks with the corpora are perfomed, the value from the Double Corpus
(numerator) has one added to it
 * The value from the Single Corpus (denominator) then has the number of V added to it
 * Numerator is divided by denominator to obtain the result
 * ’Zero’ results checked and verified as impossible 11/4
 * ’Non-zero’ results checked and verified 11/4
 * @author Glenn Barden
 * @version Final
 */

else if (smoothing == 3){ //Start plus one smoothing
try{
     FileInputStream fstream = new FileInputStream("DoubleCorpus.txt");
    DataInputStream in = new DataInputStream(fstream);
     BufferedReader brDictionary = new BufferedReader(new InputStreamReader(in));
     while ((line = brDictionary.readLine()) != null){
       linecount++;
       numerator=(line.split(delimiter));
       if(numerator[0].equals(w0w1)){
       numeratorInt = Double.parseDouble(numerator[1]);
       break;
       }
       else{
       numeratorInt = 0.0;
       }
       }
     }
     catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       try{
     FileInputStream fstream2 = new FileInputStream("SingleCorpus.txt");
    DataInputStream mate = new DataInputStream(fstream2);
     BufferedReader brSingleDictionary = new BufferedReader(new InputStreamReader(mate));
     while ((line2 = brSingleDictionary.readLine()) != null){
       linecount2++;
       denominator=(line2.split(delimiter));
       if(denominator[0].equals(w0)){
       counter2 = 0;
       denominatorInt = Double.parseDouble(denominator[1]);
       plusOne = plusOne*((numeratorInt+1)/(denominatorInt+V));
       if (((numeratorInt+1)/(denominatorInt+V))<leastLikely){
       leastLikely = ((numeratorInt+1)/(denominatorInt+V));
       leastLikelyString = w0w1;
       }
       else {
       //no body to else loop
       }
       break;
       }
       else if(!denominator[0].equals(w1)){
       counter2++;
       if (counter2 == length){
       plusOne = plusOne*((numeratorInt+1)/(V));
       if (((numeratorInt+1)/(V))<leastLikely){
       leastLikely = ((numeratorInt+1)/(V));
       leastLikelyString = w0w1;
       }
       else {
       //no body to else loop
       }
       counter2 = 0;
       break;
       }
       else{
       //No body to else loop
       }
       }
}
       linecount2 = 0;
       counter2= 0;
     }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

   if (plusOne>=thresholdValuePlusOne){ //likely
   outputBox.setText("AO: The probability of this sentence is: "+plusOne
+". This sentence is likely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(green);
         inputBox.setEditable(false);
   }
else{ //unlikely
   outputBox.setText("AO: The probability of this sentence is: "+plusOne
+". This sentence is unlikely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(red);
         inputBox.setEditable(false);
   }
elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop timer
} //End plus one smoothing

/**
 * @Witten Bell Smoothing
 * First of all this computes the MLE result
 * If MLE is zero, the zero branch is computed
 * If MLE is non-zero, the non-zero branch is computed
 * ’Zero’ results in MLE calculation checked and verified as possible 16/4
 * ’Non-zero’ results in MLE calculation checked and verified 16/4
 * @author Glenn Barden
 * @version Final
 */

else if (smoothing == 4){ //Start Witten Bell smoothing
try{
     FileInputStream fstream = new FileInputStream("DoubleCorpus.txt");
    DataInputStream in = new DataInputStream(fstream);
     BufferedReader brDictionary = new BufferedReader(new InputStreamReader(in));
     while ((line = brDictionary.readLine()) != null){
       linecount++;
       numerator=(line.split(delimiter));
       if(numerator[0].equals(w0w1)){
       numeratorInt = Double.parseDouble(numerator[1]);
       break;
       }
       else{
       numeratorInt = 0.0;
       }
       }
     }
     catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       try{
     FileInputStream fstream2 = new FileInputStream("SingleCorpus.txt");
    DataInputStream mate = new DataInputStream(fstream2);
     BufferedReader brSingleDictionary = new BufferedReader(new InputStreamReader(mate));
     while ((line2 = brSingleDictionary.readLine()) != null){
       linecount2++;
       denominator=(line2.split(delimiter));
       if(denominator[0].equals(w0)){
       denominatorInt = Double.parseDouble(denominator[1]);
       MLE = MLE*(numeratorInt/denominatorInt);
       counter++;
       break;
       }
       else{
       denominatorInt = 0.0;
       }
       }
     }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

 /**
 * @NON-ZERO Witten-Bell Count
 * The two-word substring is compared against the DoubleCorpus
 * The first word in each substring’s T value is taken from the TCorpus
 * The first word in each substring’s value is taken from the SingleCorpus
 * Answer is calculated by dividing countValue by NValue plus TValueInt
 * Results checked and verified 16/4 (checked as accurate with reduced corpora)
 * @author Glenn Barden
 * @version Final
 */
   if (MLE != 0){
   String[] wordsWB = wholeSentence.toLowerCase().split(" ");

   for (int k=length-offset; k>0 ; k--){
   String WB0 = wordsWB[k-1];
   String WB1 = wordsWB[k];
   String WB0WB1 = new String(WB0+ " " +WB1);

   try{
     FileInputStream fstreamWBDouble = new FileInputStream("DoubleCorpus.txt");
    DataInputStream inWBDouble = new DataInputStream(fstreamWBDouble);
     BufferedReader brDictionaryWBDouble = new BufferedReader
(new InputStreamReader(inWBDouble));
     while ((lineWB = brDictionaryWBDouble.readLine()) != null){
       linecount++;
       String[] countWB =(lineWB.split(delimiter));
       if(countWB[0].equals(WB0WB1)){
       countValue = Double.parseDouble(countWB[1]);
       break;
       }
       else {
   //No body to else loop
   }
     }
   }
   catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       //N AND T VALUES
       try{
     FileInputStream fstreamNew = new FileInputStream("T.txt");
    DataInputStream inNew = new DataInputStream(fstreamNew);
     BufferedReader brDictionaryNew = new BufferedReader(new InputStreamReader(inNew));
     while ((lineWBNew = brDictionaryNew.readLine()) != null){
       linecount++;
       String[] TValue =(lineWBNew.split(delimiter));
       if(TValue[0].equals(WB0)){
       TValueInt = Double.parseDouble(TValue[1]);
       }
       else{
       //No body to else loop
       }
     }
       }
       catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       try{
     FileInputStream fstream2 = new FileInputStream("SingleCorpus.txt");
    DataInputStream mate = new DataInputStream(fstream2);
     BufferedReader brSingleDictionary = new BufferedReader(new InputStreamReader(mate));
     while ((line2 = brSingleDictionary.readLine()) != null){
       linecount2++;
       String[] NValue =(line2.split(delimiter));
       if(NValue[0].equals(WB0)){
       NValueInt = Double.parseDouble(NValue[1]);
       break;
       }
       else {
       //No body to else loop
       }
       }
     }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

   WittenBellCalculator = WittenBellCalculator*(countValue/(NValueInt+TValueInt));
   if ((countValue/(NValueInt+TValueInt))<leastLikely){
   leastLikely = (countValue/(NValueInt+TValueInt));
   leastLikelyString = WB0WB1;
   }
   else{
   //No body to else loop
   }
   offset++;
   break;
       }
       }
 /**
 * @ZERO Witten-Bell Count
 * The first word in each substring’s T value is taken from the TCorpus
 * The first word’s Z Value is calculated by subtracting TValue from V
 * The first word in each substring’s value is taken from the SingleCorpus
 * Answer is calculated by dividing TValue by ((ZValueInt*NValueInt)+TValueInt
 * Results checked and verified 16/4 (checked as accurate with reduced corpora)
 * @author Glenn Barden
 * @version Final
 */
   else{
   System.out.println("ZERO LOOP");
   String[] wordsWB = wholeSentence.toLowerCase().split(" ");

   for (int k=length-1; k>0 ; k--){
   String WB0 = wordsWB[k-1];
   String WB1 = wordsWB[k];
   String WB0WB1 = new String(WB0+ " " +WB1);

   try{
     FileInputStream fstream = new FileInputStream("T.txt");
    DataInputStream in = new DataInputStream(fstream);
     BufferedReader brDictionary = new BufferedReader(new InputStreamReader(in));
     while((lineWB = brDictionary.readLine()) != null){
       linecount++;
       String[] TValue =(lineWB.split(delimiter));
       if(TValue[0].equals(WB0)){
       TValueInt = Double.parseDouble(TValue[1]);
       ZValueInt = V - TValueInt;
       break;
       }
       else{
       TValueInt = 0.0;
       ZValueInt = V - TValueInt;
       }
     }
   }
   catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       try{
     FileInputStream fstream2 = new FileInputStream("SingleCorpus.txt");
    DataInputStream mate = new DataInputStream(fstream2);
     BufferedReader brSingleDictionary = new BufferedReader(new InputStreamReader(mate));
     while((line2 = brSingleDictionary.readLine()) != null){
       linecount2++;
       String[] NValue =(line2.split(delimiter));
       if(NValue[0].equals(WB0)){
       NValueInt = Double.parseDouble(NValue[1]);
       break;
       }
       else {
       //No body to else loop
       }
       }
     }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       WittenBellCalculator =
WittenBellCalculator*(TValueInt / ((ZValueInt*NValueInt)+TValueInt));
       if ((TValueInt / ((ZValueInt*NValueInt)+TValueInt))<leastLikely){
   leastLikely = (TValueInt / ((ZValueInt*NValueInt)+TValueInt));
   leastLikelyString = WB0WB1;
   }
   else{
   //No body to else loop
   }
break;
       }
       }

   if (WittenBellCalculator>=thresholdValueWB){ //likely
   outputBox.setText("WB: The probability of this sentence is: "+WittenBellCalculator+
". This sentence is likely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(green);
         inputBox.setEditable(false);
   }
   else{ //unlikely
   outputBox.setText("WB: The probability of this sentence is: "+WittenBellCalculator+
". This sentence is unlikely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(red);
         inputBox.setEditable(false);
   }
   elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop Timer
} //End Witten Bell smoothing

/**
 * @Glenn Smoothing
 * First of all this computes the MLE result
 * This then computes Witten-Bell smoothing as above
 * ’Zero’ results in MLE calculation checked and verified as possible 16/4
 * ’Non-zero’ results in MLE calculation checked and verified 16/4
 * Result from Witten-Bell section verified 17/4
 * @author Glenn Barden
 * @version Final
 */
else if (smoothing == 5){ //Start Glenn smoothing
try{
     FileInputStream fstream = new FileInputStream("DoubleCorpus.txt");
    DataInputStream in = new DataInputStream(fstream);
     BufferedReader brDictionary = new BufferedReader(new InputStreamReader(in));
     while ((line = brDictionary.readLine()) != null){
       linecount++;
       numerator=(line.split(delimiter));
       if(numerator[0].equals(w0w1)){
       numeratorInt = Double.parseDouble(numerator[1]);
       break;
       }
       else{
       numeratorInt = 0.0;
       }
       }
     }
     catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       try{
     FileInputStream fstream2 = new FileInputStream("SingleCorpus.txt");
    DataInputStream mate = new DataInputStream(fstream2);
     BufferedReader brSingleDictionary = new BufferedReader(new InputStreamReader(mate));
     while ((line2 = brSingleDictionary.readLine()) != null){
       linecount2++;
       denominator=(line2.split(delimiter));
       if(denominator[0].equals(w0)){
       denominatorInt = Double.parseDouble(denominator[1]);
       MLE = MLE*(numeratorInt/denominatorInt);
       counter++;
       break;
       }
       else{
       denominatorInt = 0.0;
       }
       }
     }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

   //NON-ZERO COUNT
   if (MLE != 0){
   String[] wordsGS = wholeSentence.toLowerCase().split(" ");

   for (int l=length-offset; l>0 ; l--){
   String GS0 = wordsGS[l-1];
   String GS1 = wordsGS[l];
   String GS0GS1 = new String(GS0+ " " +GS1);

   try{
     FileInputStream fstreamGSDouble = new FileInputStream("DoubleCorpus.txt");
    DataInputStream inGSDouble = new DataInputStream(fstreamGSDouble);
     BufferedReader brDictionaryGSDouble = new BufferedReader
(new InputStreamReader(inGSDouble));
     while ((lineGS = brDictionaryGSDouble.readLine()) != null){
       linecount++;
       String[] countGS =(lineGS.split(delimiter));
       if(countGS[0].equals(GS0GS1)){
       countValue = Double.parseDouble(countGS[1]);
       break;
       }
       else {
   //No body to else loop
   }
     }
   }
   catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       //N AND T VALUES
       try{
     FileInputStream fstreamNew = new FileInputStream("T.txt");
    DataInputStream inNew = new DataInputStream(fstreamNew);
     BufferedReader brDictionaryNew = new BufferedReader(new InputStreamReader(inNew));
     while ((lineGSNew = brDictionaryNew.readLine()) != null){
       linecount++;
       String[] TValue =(lineGSNew.split(delimiter));
       if(TValue[0].equals(GS0)){
       TValueInt = Double.parseDouble(TValue[1]);
       }
       else{
       //No body to else loop
       }
     }
       }
       catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       try{
     FileInputStream fstream2 = new FileInputStream("SingleCorpus.txt");
    DataInputStream mate = new DataInputStream(fstream2);
     BufferedReader brSingleDictionary = new BufferedReader(new InputStreamReader(mate));
     while ((line2 = brSingleDictionary.readLine()) != null){
       linecount2++;
       String[] NValue =(line2.split(delimiter));
       if(NValue[0].equals(GS0)){
       NValueInt = Double.parseDouble(NValue[1]);
       break;
       }
       else {
       //No body to else loop
       }
       }
     }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

   GlennCalculator = GlennCalculator*(countValue/(NValueInt+TValueInt));
   if ((countValue/(NValueInt+TValueInt))<leastLikely){
   leastLikely = (countValue/(NValueInt+TValueInt));
   leastLikelyString = GS0GS1;
   }
   else{
   //No body to else loop
   }
   offset++;
   break;
       }
       }
       //ZERO COUNT
   else{
   System.out.println("ZERO LOOP");
   String[] wordsGS = wholeSentence.toLowerCase().split(" ");

   for (int l=length-1; l>0 ; l--){
   String GS0 = wordsGS[l-1];
   String GS1 = wordsGS[l];
   String GS0GS1 = new String(GS0+ " " +GS1);

   try{
     FileInputStream fstream = new FileInputStream("T.txt");
    DataInputStream in = new DataInputStream(fstream);
     BufferedReader brDictionary = new BufferedReader(new InputStreamReader(in));
     while((lineGS = brDictionary.readLine()) != null){
       linecount++;
       String[] TValue =(lineGS.split(delimiter));
       if(TValue[0].equals(GS0)){
       TValueInt = Double.parseDouble(TValue[1]);
       ZValueInt = V - TValueInt;
       break;
       }
       else{
       TValueInt = 0.0;
       ZValueInt = V - TValueInt;
       }
     }
   }
   catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

       try{
     FileInputStream fstream2 = new FileInputStream("SingleCorpus.txt");
    DataInputStream mate = new DataInputStream(fstream2);
     BufferedReader brSingleDictionary = new BufferedReader(new InputStreamReader(mate));
     while((line2 = brSingleDictionary.readLine()) != null){
       linecount2++;
       String[] NValue =(line2.split(delimiter));
       if(NValue[0].equals(GS0)){
       NValueInt = Double.parseDouble(NValue[1]);
       break;
       }
       else {
       //No body to else loop
       }
       }
     }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }
       GlennCalculator = GlennCalculator*(TValueInt / ((ZValueInt*NValueInt)+TValueInt));
       if ((TValueInt / ((ZValueInt*NValueInt)+TValueInt))<leastLikely){
   leastLikely = (TValueInt / ((ZValueInt*NValueInt)+TValueInt));
   leastLikelyString = GS0GS1;
   }
   else{
   //No body to else loop
   }
break;
       }
       GlennCalculator = ((GlennCalculator)/(sumOfDoubleCorpus)); //To reduce value of
Zero branch answers
       }
       GlennCalculator = GlennCalculator*(length - Math.pow(1,length-1)); //To reduce
value of short strings and increase those of long strings

   if (GlennCalculator>=thresholdValueGS){ //likely
   outputBox.setText("GS: The probability of this sentence is: "+GlennCalculator+
". This sentence is likely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(green);
         inputBox.setEditable(false);
   }
   else{ //unlikely
   outputBox.setText("GS: The probability of this sentence is: "+GlennCalculator+
". This sentence is unlikely.");
   likelihoodCheck.setEnabled(true);
         spellCheck.setEnabled(false);
         colourOutput.setIcon(red);
         inputBox.setEditable(false);
   }
   elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop Timer
}
}
}
}

//Start Application
public Application(){
super("Spell Check and Sentence Likelihood Analyser"); //Window title

JMenu fileMenu = new JMenu ("File"); //File menu
fileMenu.setMnemonic (’F’);
JMenu editMenu = new JMenu ("Edit"); //Edit menu
editMenu.setMnemonic (’E’);
JMenu toolsMenu = new JMenu ("Tools"); //Tools menu
toolsMenu.setMnemonic (’T’);
JMenu helpMenu = new JMenu ("Help"); //Help menu
helpMenu.setMnemonic (’H’);

//ADD ITEMS TO FILE MENU
//OPEN
JMenuItem openDocument = new JMenuItem ("Open...", new ImageIcon("open.png"));
openDocument.setMnemonic (’O’);
openDocument.setAccelerator(KeyStroke.getKeyStroke("ctrl O"));
openDocument.setToolTipText("Open a previously saved document.");
fileMenu.add(openDocument);
//LINE
fileMenu.addSeparator();
//SAVE
JMenuItem saveDocument = new JMenuItem ("Save...", new ImageIcon("save.png"));
saveDocument.setMnemonic (’S’);
saveDocument.setAccelerator(KeyStroke.getKeyStroke("ctrl S"));
saveDocument.setToolTipText("Save your current document.");
fileMenu.add(saveDocument);
//LINE
fileMenu.addSeparator();
//PRINT INPUT
JMenuItem printInput = new JMenuItem ("Print Input...", new ImageIcon("print.gif"));
printInput.setAccelerator(KeyStroke.getKeyStroke("ctrl P"));
printInput.setToolTipText("Print your current input.");
fileMenu.add(printInput);
//PRINT OUTPUT
JMenuItem printOutput = new JMenuItem ("Print Output...");
printOutput.setToolTipText("Print the current system output.");
fileMenu.add(printOutput);
//LINE
fileMenu.addSeparator();
//EXIT
JMenuItem exitItem = new JMenuItem ("Exit");
exitItem.setMnemonic (’x’);
exitItem.setAccelerator(KeyStroke.getKeyStroke("alt F4"));
exitItem.setToolTipText("Close the current document, discarding any unsaved changes.");
fileMenu.add(exitItem);

//ADD ITEMS TO EDIT MENU
//UNDO
JMenuItem undoItem = new JMenuItem ("Undo", new ImageIcon("undo.png"));
undoItem.setMnemonic (’U’);
undoItem.setAccelerator(KeyStroke.getKeyStroke("ctrl Z"));
undoItem.setToolTipText("Revert the last change made to the document.");
editMenu.add(undoItem);
//REDO
JMenuItem redoItem = new JMenuItem ("Redo", new ImageIcon("redo.png"));
redoItem.setMnemonic (’R’);
redoItem.setAccelerator(KeyStroke.getKeyStroke("ctrl Y"));
redoItem.setToolTipText("Re-perform the last change made to the document.");
editMenu.add(redoItem);
//LINE
editMenu.addSeparator();
//CUT
JMenuItem cutItem = new JMenuItem ("Cut", new ImageIcon("cut.png"));
cutItem.setMnemonic (’t’);
cutItem.setAccelerator(KeyStroke.getKeyStroke("ctrl X"));
cutItem.setToolTipText("Remove the selected text and temporarily store it in memory.");
editMenu.add(cutItem);
//COPY
JMenuItem copyItem = new JMenuItem ("Copy", new ImageIcon("copy.png"));
copyItem.setMnemonic (’C’);
copyItem.setAccelerator(KeyStroke.getKeyStroke("ctrl C"));
copyItem.setToolTipText("Copy the selected text and temporarily store it in memory.");
editMenu.add(copyItem);
//PASTE
JMenuItem pasteItem = new JMenuItem ("Paste", new ImageIcon("paste.png"));
pasteItem.setMnemonic (’P’);
pasteItem.setAccelerator(KeyStroke.getKeyStroke("ctrl V"));
pasteItem.setToolTipText("Insert text currently held in temporary memory into the
document.");
editMenu.add(pasteItem);
//LINE
editMenu.addSeparator();
//SELECT ALL
JMenuItem selectAllItem = new JMenuItem ("Select All");
selectAllItem.setMnemonic (’L’);
selectAllItem.setAccelerator(KeyStroke.getKeyStroke("ctrl A"));
selectAllItem.setToolTipText("Select all of the input text.");
editMenu.add(selectAllItem);

//ADD ITEMS TO TOOLS MENU
//CLEAR ALL
JMenuItem clearItem = new JMenuItem ("Clear All", new ImageIcon("clear.png"));
clearItem.setMnemonic (’A’);
clearItem.setToolTipText("Remove input text and output results. ");
toolsMenu.add(clearItem);
//LINE
toolsMenu.addSeparator();
//VIEW ALL MISTAKES
JMenuItem viewMistakes = new JMenuItem ("View All Spelling Mistakes",
new ImageIcon("mistakes.png"));
viewMistakes.setMnemonic (’k’);
viewMistakes.setAccelerator(KeyStroke.getKeyStroke("ctrl K"));
viewMistakes.setToolTipText("View the spelling errors in the last run check of this
document.");
toolsMenu.add(viewMistakes);
//VIEW POSSIBLE TYPOS
JMenuItem viewTypos = new JMenuItem ("View Possible Typos", new ImageIcon("typo.png"));
viewTypos.setMnemonic (’o’);
viewTypos.setAccelerator(KeyStroke.getKeyStroke("ctrl T"));
viewTypos.setToolTipText("View the most likely typographically wrong words in this
document.");
toolsMenu.add(viewTypos);
//LINE
toolsMenu.addSeparator();
//TIME TAKEN
JMenu timeTaken = new JMenu ("Time Taken");
timeTaken.setMnemonic (’T’);
toolsMenu.add(timeTaken);
//SUBMENU IN TIME TAKEN
ButtonGroup groupTimeTaken = new ButtonGroup();
//SPELLING TIME
JMenuItem spellingTime = new JMenuItem ("View Spelling");
spellingTime.setMnemonic (’S’);
spellingTime.setToolTipText("View the time taken to perform the last spell check.");
groupTimeTaken.add(spellingTime);
timeTaken.add(spellingTime);
//LIKELIHOOD TIME
JMenuItem likelihoodTime = new JMenuItem ("View Likelihood");
likelihoodTime.setMnemonic (’L’);
likelihoodTime.setToolTipText("View the time taken to perform the last likelihood check.");
groupTimeTaken.add(likelihoodTime);
timeTaken.add(likelihoodTime);
//LINE
toolsMenu.addSeparator();
//CHANGE SMOOTHING
JMenu changeSmoothing = new JMenu ("Change Smoothing");
changeSmoothing.setMnemonic (’O’);
toolsMenu.add(changeSmoothing);
//SUBMENU IN CHANGE SMOOTHING
ButtonGroup group = new ButtonGroup();
//Uniform Event Space
JRadioButtonMenuItem uniformEventSpace = new
JRadioButtonMenuItem("Uniform Event Space");
group.add(uniformEventSpace);
changeSmoothing.add(uniformEventSpace);
//Frequentist Event Space
JRadioButtonMenuItem frequentistEventSpace = new
JRadioButtonMenuItem("Frequentist Event Space");
group.add(frequentistEventSpace);
changeSmoothing.add(frequentistEventSpace);
//MLE
JRadioButtonMenuItem maximumLikelihoodEstimation = new
JRadioButtonMenuItem("Maximum Likelihood Estimation");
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

//ADD ITEMS TO HELP MENU
//INTRODUCTION
JMenuItem introductionItem = new JMenuItem ("Introduction", new ImageIcon("help.png"));
introductionItem.setMnemonic (’I’);
introductionItem.setAccelerator(KeyStroke.getKeyStroke("ctrl H"));
introductionItem.setToolTipText("View the system documentation. ");
helpMenu.add(introductionItem);
//ABOUT
JMenuItem aboutItem = new JMenuItem ("About");
aboutItem.setMnemonic (’B’);
aboutItem.setToolTipText("View information about the system.");
helpMenu.add(aboutItem);

//ACTION LISTENERS
//FILE MENU
//OPEN
openDocument.addActionListener(new ActionListener(){
public void actionPerformed(ActionEvent e){
JFileChooser fc = new JFileChooser();
fc.addChoosableFileFilter(new TextFilter());
int returnVal = fc.showOpenDialog(inputBox);

try{
        String strLine;
File selectedFile = fc.getSelectedFile();
        FileInputStream in = new FileInputStream(selectedFile);
BufferedReader br = new BufferedReader(new InputStreamReader(in));
while ((strLine = br.readLine()) != null){
inputBox.setText(strLine);
}
        }
        catch(Exception ae){
        //No body to catch loop
        }
        while (returnVal == JFileChooser.APPROVE_OPTION
&& !fc.getSelectedFile().getName().endsWith(".txt")) {
       JOptionPane.showMessageDialog(inputBox, "The file " + fc.getSelectedFile()
+ " is not a supported file format.", "Error", JOptionPane.ERROR_MESSAGE);
       inputBox.setText("");
    break;
     }
}
});
//SAVE
saveDocument.addActionListener(new ActionListener(){
public void actionPerformed(ActionEvent e){
JFileChooser fc = new JFileChooser();
int returnVal = fc.showSaveDialog(inputBox);
if (returnVal == JFileChooser.APPROVE_OPTION){
            String filename = fc.getSelectedFile().getAbsolutePath();
            File file = new File(filename);
if (file.exists()){
int r = JOptionPane.showConfirmDialog(inputBox,
"Are you sure that you wish to overwrite file: \n"+filename+"?",
"Overwrite?", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION){
            try{
      BufferedWriter bw = new BufferedWriter(new FileWriter(filename));
      bw.write(inputBox.getText());
    bw.flush();
    bw.close();
    }
   catch (IOException ioe){
   //No body to catch loop
    }
            }
            else{
            fc.showSaveDialog(inputBox);
            }
            }
            else{
    try{
      BufferedWriter bw = new BufferedWriter(new FileWriter(filename));
      bw.write(inputBox.getText());
    bw.flush();
    bw.close();
    }
   catch (IOException ioe){
   //No body to catch loop
    }
}
}
}
});
//PRINT INPUT
printInput.addActionListener(new ActionListener(){
public void actionPerformed(ActionEvent e){
if (inputBox.getText().equals("")){
JOptionPane.showMessageDialog(inputBox,
"Cannot print empty input string.", "Error", JOptionPane.ERROR_MESSAGE);
}
else{
try{
inputBox.print();
}
catch(Exception ae){
//No body to catch loop
}
}
}
});
//PRINT OUTPUT
printOutput.addActionListener(new ActionListener(){
public void actionPerformed(ActionEvent e){
if(outputBox.getText().equals("")){
JOptionPane.showMessageDialog(inputBox,
"Cannot print empty output string.", "Error", JOptionPane.ERROR_MESSAGE);
}
else{
try{
outputBox.print();
}
catch(Exception ae){
//No body to catch loop
}
}
}
});
//EXIT
exitItem.addActionListener(new ActionListener(){
public void actionPerformed(ActionEvent e){
int exit = JOptionPane.showConfirmDialog(inputBox,
"Are you sure that you wish to exit?", "Exit?", JOptionPane.YES_NO_OPTION,
JOptionPane.WARNING_MESSAGE);
if (exit == JOptionPane.YES_OPTION){
System.exit(0);
}
else {
//No body to else loop
}
}
});

//EDIT MENU
//UNDO
     undoItem.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent e){
         if (um.canUndo()){
           um.undo();
         }
         else {
           //No body to else loop
         }
       }
     });
//REDO
redoItem.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent e){
         if (um.canRedo()){
           um.redo();
         }
         else{
           //No body to else loop
         }
       }
     });
//CUT
cutItem.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         inputBox.cut();
        }
     });
//COPY
copyItem.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         inputBox.copy();
        }
     });
//PASTE
pasteItem.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         inputBox.paste();
       }
     });
    //SELECT ALL
    selectAllItem.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         inputBox.selectAll();
       }
     });

//TOOLS MENU
//CLEAR ALL
clearItem.addActionListener(new ActionListener(){
public void actionPerformed (ActionEvent event){
inputBox.setText("");
inputBox.setEditable(true);
spellCheck.setEnabled(true);
likelihoodCheck.setEnabled(false);
outputBox.setText("");
colourOutput.setIcon(blank);
wrongWords.clear();
correctWords.clear();
elapseSpellTime = 0.0;
elapseLikelihoodTime = 0.0;
leastLikely = 1.0;
leastLikelyString ="";
}
}
);
//VIEW ALL MISTAKES
viewMistakes.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
       if (wrongWords.isEmpty()){
       JOptionPane.showMessageDialog(inputBox,
"There were no incorrectly spelt words on the last\nperformed check,
or no check has taken place.", "List of Mistakes", JOptionPane.INFORMATION_MESSAGE);
       }
       else {
         JOptionPane.showMessageDialog(inputBox, "The following "+
wrongWords.size()+" words are spelt incorrectly:\n"+wrongWords,
"List of Mistakes", JOptionPane.INFORMATION_MESSAGE);
       }
       }
     });
    //VIEW POSSIBLE TYPOS
    viewTypos.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
       if (leastLikelyString.equals("")){ //No check performed
       JOptionPane.showMessageDialog(inputBox,
"No check has yet been performed.",
"Most Likely Typos", JOptionPane.INFORMATION_MESSAGE);
       }
       else if (leastLikelyString.equals("UES")){
       JOptionPane.showMessageDialog(inputBox,
"In UES all strings have the same probability.\n
Change smoothing to obtain the most likely typos.",
"Most Likely Typos", JOptionPane.INFORMATION_MESSAGE);
       }
       else if (leastLikelyString.equals("MLE")){
       JOptionPane.showMessageDialog(inputBox,
"Unable to obtain least likely probability in\nMLE when probability is equal to 0.",
"Most Likely Typos", JOptionPane.INFORMATION_MESSAGE);
       }
       else {
         JOptionPane.showMessageDialog(inputBox,
"The following two word string contains the lowest probability\n
of your entered sentence:\n \""+leastLikelyString+ "\"", "Most Likely Typos",
JOptionPane.INFORMATION_MESSAGE);
       }
       }
     });
//VIEW SPELLING TIME TAKEN
spellingTime.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
       if (elapseSpellTime == 0.0){
       JOptionPane.showMessageDialog(inputBox,
"No spell check has taken place.",
"Time Taken for Spelling Result",
JOptionPane.INFORMATION_MESSAGE);
       }
       else {
         JOptionPane.showMessageDialog(inputBox,
"The last spell check took "+(int)elapseSpellTime
+"milliseconds (ms).", "Time Taken for Spelling Result",
JOptionPane.INFORMATION_MESSAGE);
       }
       }
     });
//VIEW LIKELIHOOD TIME TAKEN
likelihoodTime.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
       if (elapseLikelihoodTime == 0.0){
       JOptionPane.showMessageDialog(inputBox, "No likelihood check
has taken place.", "Time Taken for Likelihood Result",
JOptionPane.INFORMATION_MESSAGE);
       }
       else {
         JOptionPane.showMessageDialog
(inputBox, "The last likelihood check took "+(int)elapseLikelihoodTime
+"milliseconds (ms).", "Time Taken for Likelihood Result",
JOptionPane.INFORMATION_MESSAGE);
       }
       }
     });
//CHANGE SMOOTHING
//RADIO BUTTONS
//Uniform Event Space
uniformEventSpace.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 0;
         leastLikelyString ="";
         leastLikely = 1.0;
       }
     });
//Frequentist Event Space
frequentistEventSpace.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 1;
         leastLikelyString ="";
         leastLikely = 1.0;
       }
    });
//MLE
maximumLikelihoodEstimation.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev) {
         smoothing = 2;
         leastLikelyString ="";
         leastLikely = 1.0;
       }
     });
//PLUS-ONE
plusOne.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 3;
         leastLikelyString ="";
         leastLikely = 1.0;
       }
     });
//WITTEN-BELL
wittenBell.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 4;
         leastLikelyString ="";
         leastLikely = 1.0;
       }
     });
    //WITTEN-BELL
glennSmoothing.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
         smoothing = 5;
         leastLikelyString ="";
         leastLikely = 1.0;
       }
     });

//HELP MENU
//INTRODUCTION ITEM
introductionItem.addActionListener(new ActionListener(){
public void actionPerformed (ActionEvent event){
try{
Runtime.getRuntime().exec
("rundll32 url.dll,FileProtocolHandler " + "UserApplicationde.pdf");
}
catch (Exception e){
//No body to catch loop
}
}
});
//ABOUT
aboutItem.addActionListener(new ActionListener(){
       public void actionPerformed(ActionEvent ev){
       JOptionPane aboutOptionPane = new JOptionPane ();
         aboutOptionPane.showMessageDialog(inputBox, "Created by
Glenn Barden 2010", "Spell Checker and Likelihood Analyser",
JOptionPane.PLAIN_MESSAGE, new ImageIcon("aboutIcon.gif"));
       }
     });

/**
 * @Create JMenuBar
 * -----------------------
 * File Edit Tools Help
 * -----------------------
 * @author Glenn Barden
 * @version Final
 */
JMenuBar bar = new JMenuBar ();
setJMenuBar (bar);
//Add file, edit, tools and help to JMenuBar
bar.add (fileMenu);
bar.add (editMenu);
bar.add (toolsMenu);
bar.add (helpMenu);

nameLabel = new JLabel ("Please enter your sentence below:");
inputBox = new JTextArea(2,25);
inputBox.setLineWrap(true);
//Add Undo Manager to inputBox
um = new UndoManager();
     inputBox.getDocument().addUndoableEditListener(um);
JScrollPane inputScrollPane = new JScrollPane(inputBox);
outputBox = new JTextArea ();
outputBox.setEditable(false);
outputBox.setLineWrap(true);
outputBox.setWrapStyleWord(true);
outputBox.setOpaque (false);
Font font = new Font("Arial", Font.BOLD, 12);
outputBox.setFont(font);
JScrollPane outputScrollPane = new JScrollPane(outputBox);
colourOutput.setIcon(blank);

spellCheck = new JButton ("Spell Check");
spellCheck.setMnemonic(KeyEvent.VK_S);
spellCheck.addActionListener(this);
likelihoodCheck = new JButton ("Likelihood Check");
likelihoodCheck.setMnemonic(KeyEvent.VK_L);
likelihoodCheck.addActionListener(this);
likelihoodCheck.setEnabled(false);

this.setSize(500,400);
this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

JPanel inputFlow = new JPanel();
inputFlow.setLayout (new BorderLayout());
inputFlow.add(inputScrollPane, BorderLayout.CENTER);

JPanel outputFlow = new JPanel();
outputFlow.setLayout (new BorderLayout());
outputFlow.add(outputScrollPane, BorderLayout.CENTER);
outputFlow.add(colourOutput, BorderLayout.EAST);

JPanel buttonPane = new JPanel();
buttonPane.setLayout (new FlowLayout());
buttonPane.add(spellCheck);
buttonPane.add(likelihoodCheck);

JPanel topPane = new JPanel();
topPane.setLayout(new BorderLayout());
topPane.add(nameLabel, BorderLayout.NORTH);
topPane.add(inputFlow, BorderLayout.CENTER);

JPanel bottomPane = new JPanel();
bottomPane.setLayout(new BorderLayout());
bottomPane.add(outputFlow, BorderLayout.CENTER);
bottomPane.add(buttonPane, BorderLayout.SOUTH);

JPanel whole = new JPanel();
whole.setLayout(new GridLayout(2,1));
whole.add (topPane);
whole.add (bottomPane);
this.setContentPane(whole);
}

public static void main (String [] args){
JFrame frame = new Application();
frame.getRootPane().setWindowDecorationStyle(JRootPane.FRAME);
frame.setUndecorated(true);
frame.setVisible(true);
frame.setIconImage(Toolkit.getDefaultToolkit().getImage("frameicon.png"));
}
}
//}END
