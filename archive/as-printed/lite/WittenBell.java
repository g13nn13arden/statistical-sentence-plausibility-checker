/**
 * @Witten Bell Smoothing
 * First of all this computes the MLE result
 * If MLE is zero, the zero branch is computed
 * If MLE is non-zero, the non-zero branch is computed
 * ’Zero’ results in MLE calculation checked and verified as possible 17/4
 * ’Non-zero’ results in MLE calculation checked and verified 17/4
 * @author Glenn Barden
 * @version Final
 */

import java.io.*;

public class WittenBell extends GUI implements Runnable{

String enteredSentence;

WittenBell(String enteredSentence){
this.enteredSentence = enteredSentence;
}

    public void run() {
     //BEGIN LIKELIHOOD CHECK
     Double numeratorInt =1.0;
     Double denominatorInt =1.0;
     Double MLE = 1.0;
     Double V = 1000000.0; //Number of words in Brown Corpus
Double WittenBellCalculator = 1.0;
Double ZValueInt = 1.0;
Double NValueInt = 1.0;
Double TValueInt = 1.0;
Double countValue = 1.0;
Double thresholdValueWB = 0.000000000000000119861639910954;
int offset = 1;
int counter = 1;
int linecount2= 0;
int linecount = 0;
int length = 0;
String line;
String line2;
String lineWB;
String lineWBNew;
String[] numerator;
String[] denominator;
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

 /**
 * @NON-ZERO Witten-Bell Count
 * The two-word substring is compared against the DoubleCorpus
 * The first word in each substring’s T value is taken from the TCorpus
 * The first word in each substring’s value is taken from the SingleCorpus
 * Answer is calculated by dividing countValue by NValue plus TValueInt
 * Results checked and verified 17/4 (checked as accurate with reduced corpora)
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
 * Results checked and verified 17/4 (checked as accurate with reduced corpora)
 * @author Glenn Barden
 * @version Final
 */
   else{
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

WittenBellCalculator = WittenBellCalculator*(TValueInt /
((ZValueInt*NValueInt)+TValueInt));
break;
       }
       }

if (WittenBellCalculator>=thresholdValueWB){ //likely
   System.out.println("WB: The probability of this sentence is: "+WittenBellCalculator
+". This sentence is likely.");
   }
else{ //unlikely
   System.out.println("WB: The probability of this sentence is: "+WittenBellCalculator
+". This sentence is unlikely.");
   }
elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop Timer
} //End Witten Bell smoothing
}
}
