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

import java.io.*;

public class MLE extends GUI implements Runnable{

String enteredSentence;

MLE(String enteredSentence){
this.enteredSentence = enteredSentence;
}

    public void run() {
     //BEGIN LIKELIHOOD CHECK
     Double thresholdValueMLE = 0.00000000270200990978616;
     Double numeratorInt =1.0;
     Double denominatorInt =1.0;
Double MLE = 1.0;
int counter = 1;
int linecount = 0;
   int linecount2= 0;
   int length = 0;
String[] denominator;
String line2;
String[] numerator;
String line;
String delimiter = "%";
String acceptedEnteredSentence = enteredSentence;
    String enteredSentenceNoStops = acceptedEnteredSentence.replace (".", "");
String enteredSentenceNoCommas = enteredSentenceNoStops.replace (",", "");
String enteredSentenceNoExclamation = enteredSentenceNoCommas.replace ("!", "");
String enteredSentenceNoQuestion = enteredSentenceNoExclamation.replace ("?", "");
String enteredSentenceNoSpeech = enteredSentenceNoQuestion.replace ("\"", "");
String wholeSentence = enteredSentenceNoSpeech.replace ("-", " ");
    String[] words = wholeSentence.toLowerCase().split(" ");

        for(int i = 0; i <words.length;i++){
     length++;
}

for (int i=length; i>1 ; i--){
       String w0 = words[i-2];
    String w1 = words[i-1];
    String w0w1 = new String(w0+ " " +w1);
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
  if (MLE>=thresholdValueMLE && counter == length){ //likely
   System.out.println("MLE: The probability of this sentence is: "+MLE
+". This sentence is likely.");
   }
else if (counter != length || MLE == 0.0){ //unlikely with zero probability
   System.out.println("MLE: The probability of this sentence is: 0. This sentence is unlikely.");
}
else{ //unlikely with non-zero probability
   System.out.println("MLE: The probability of this sentence is: "+MLE
+". This sentence is unlikely.");
   }
elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop timer
} //End maximum likelihood estimation (MLE)
}
}
//}END
