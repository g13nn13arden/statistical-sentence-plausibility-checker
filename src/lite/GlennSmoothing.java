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

import java.io.*;

public class GlennSmoothing extends GUI implements Runnable{

String enteredSentence;

GlennSmoothing(String enteredSentence){
this.enteredSentence = enteredSentence;
}

    public void run() {
     //BEGIN LIKELIHOOD CHECK
     Double numeratorInt =1.0;
     Double denominatorInt =1.0;
     Double MLE = 1.0;
     Double ZValueInt = 1.0;
Double NValueInt = 1.0;
Double TValueInt = 1.0;
Double V = 1000000.0; //Number of words in Brown Corpus
Double sumOfDoubleCorpus = 406942.0; //Sum of all values in DoubleCorpus.txt
Double WittenBellCalculator = 1.0;
Double GlennCalculator = 1.0;
Double thresholdValueGS = 0.000000000000000000000000000579;
Double countValue = 1.0;
int offset = 1;
int counter = 1;
int length = 0;
int linecount = 0;
int linecount2= 0;
String line;
String line2;
String lineGS;
String lineGSNew;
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
   offset++;
   break;
       }
       }
       //ZERO COUNT
   else{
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
    break;
       }
       GlennCalculator = ((GlennCalculator)/(sumOfDoubleCorpus));
       }
       GlennCalculator = GlennCalculator*(length - Math.pow(1,length-1));

   if (GlennCalculator>=thresholdValueGS){ //likely
   System.out.println("GS: The probability of this sentence is: "+GlennCalculator
+". This sentence is likely.");
   }
   else{ //unlikely
   System.out.println("GS: The probability of this sentence is: "+GlennCalculator
+". This sentence is unlikely.");
   }
   elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop Timer
}
     }
}
