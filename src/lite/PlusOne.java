/**
 * @PlusOne Smoothing
 * Takes each two word substring and compares with the result for those two words together
in ’DoubleCorpus.txt’
 * Then takes the first word of each two word substring and compares with the result for
that word in ’SingleCorpus.txt’
 * The result here, unlike MLE can never equal zero
 * Once the checks with the corpora are perfomed, the value from the Double Corpus
(numerator) has one added to it
 * The value from the Single Corpus (denominator) then has the number of V added to it
 * Numerator is divided by denominator to obtain the result
 * ’Zero’ results checked and verified as impossible 17/4
 * ’Non-zero’ results checked and verified 17/4
 * @author Glenn Barden
 * @version Final
 */

import java.io.*;

public class PlusOne extends GUI implements Runnable{

String enteredSentence;

PlusOne(String enteredSentence){
this.enteredSentence = enteredSentence;
}

    public void run() {
     //BEGIN LIKELIHOOD CHECK
     Double plusOne = 1.0;
     Double V = 1000000.0; //Number of words in Brown Corpus
     Double thresholdValuePlusOne = 0.000000000000002153;
Double denominatorInt =1.0;
Double numeratorInt =1.0;
int counter = 0;
int length = 0;
int linecount = 0;
int linecount2= 0;
String[] numerator;
String[] denominator;
String line2;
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
    counter = 0;
    denominatorInt = Double.parseDouble(denominator[1]);
    plusOne = plusOne*((numeratorInt+1)/(denominatorInt+V));
    break;
    }
       else if(!denominator[0].equals(w1)){
       counter++;
       if (counter == length){
       plusOne = plusOne*((numeratorInt+1)/(V));
       counter = 0;
       break;
       }
       else{
       //No body to else loop
       }
       }
}
       linecount2 = 0;
       counter= 0;
    }
  catch (Exception e){
       System.err.println("Error: " + e.getMessage());
   }

if (plusOne>=thresholdValuePlusOne){ //likely
System.out.println("AO: The probability of this sentence is: "+plusOne
+". This sentence is likely.");
   }
else{ //unlikely
   System.out.println("AO: The probability of this sentence is: "+plusOne
+". This sentence is unlikely.");
   }
elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop timer
} //End plus one smoothing
    }
}
//}END
