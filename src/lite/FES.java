/**
 * @FES Smoothing
 * Takes each word individually and compares with the result for that word in
’SingleCorpus.txt’
 * The number retrieved is then divided by the sumOfSingleCorpus
 * ’Zero’ results checked and verified 17/4
 * ’Non-zero’ results checked and verified 17/4
 * @author Glenn Barden
 * @version Final
 */

import java.io.*;

public class FES extends GUI implements Runnable{

String enteredSentence;

FES(String enteredSentence){
this.enteredSentence = enteredSentence;
}

    public void run() {
     //BEGIN LIKELIHOOD CHECK
Double FES = 1.0;
Double sumOfSingleCorpus = 769460.0; //Sum of all values in SingleCorpus.txt
Double numeratorIntFES = 1.0;
Double thresholdValueFES = 0.0000000000036834356959525;
int linecount= 0;
int length = 0;
int counterFES = 0;
String line;
  String delimiter = "%";
  String acceptedEnteredSentence = enteredSentence;
  String[] numeratorFES;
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
     String[] wordsFES = wholeSentence.toLowerCase().split(" ");
for (int j=length-1; j>-1 ; j--){
try{
     FileInputStream fstream3 = new FileInputStream("SingleCorpus.txt");
     DataInputStream FESCalculation = new DataInputStream(fstream3);
BufferedReader brSingleDictionary = new BufferedReader
(new InputStreamReader(FESCalculation));
while ((line = brSingleDictionary.readLine()) != null){
       linecount++;
       numeratorFES=(line.split(delimiter));
       if(numeratorFES[0].equals(wordsFES[j])){
       numeratorIntFES = Double.parseDouble(numeratorFES[1]);
       FES = FES*(numeratorIntFES/sumOfSingleCorpus);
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
System.out.println("FES: The probability of this sentence is: "+FES
+". This sentence is likely.");
   }
else if (counterFES != length){ //unlikely
   System.out.println("FES: The probability of this sentence is: 0. This sentence is unlikely.");
   }
else{ //unlikely
   System.out.println("FES: The probability of this sentence is: "+FES
+". This sentence is unlikely.");
   }
elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop timer
break;
} //End frequentist event space (FES)
}
}
//}END
